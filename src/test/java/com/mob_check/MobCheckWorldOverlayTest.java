package com.mob_check;

import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.Rectangle2D;
import java.util.Collections;
import java.util.List;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;

import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.Point;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;

public class MobCheckWorldOverlayTest
{
	private MobCheckWorldOverlay worldOverlay;
	private Client client;
	private MobCheckPlugin plugin;
	private MobCheckConfig config;
	private Graphics2D graphics;
	private Font originalFont;
	private Stroke originalStroke;

	@Before
	public void setUp()
	{
		client = mock(Client.class);
		plugin = mock(MobCheckPlugin.class);
		config = mock(MobCheckConfig.class);
		graphics = mock(Graphics2D.class);

		originalFont = new Font("Dialog", Font.PLAIN, 12);
		originalStroke = new BasicStroke(1f);
		when(graphics.getFont()).thenReturn(originalFont);
		when(graphics.getStroke()).thenReturn(originalStroke);

		when(config.highlightThreatNpc()).thenReturn(true);
		when(config.highlightNpcTrueTile()).thenReturn(true);
		when(config.warningThreshold()).thenReturn(1);

		worldOverlay = new MobCheckWorldOverlay(client, plugin, config);
	}

	@Test
	public void testRenderDisabledReturnsNull()
	{
		when(config.highlightThreatNpc()).thenReturn(false);
		when(config.highlightNpcTrueTile()).thenReturn(false);

		assertNull(worldOverlay.render(graphics));
		verify(plugin, never()).getActiveAttacks();
	}

	@Test
	public void testRenderNoAttacksReturnsNull()
	{
		when(plugin.getActiveAttacks()).thenReturn(Collections.emptyList());

		assertNull(worldOverlay.render(graphics));
	}

	private static MobCheckPlugin.AttackState npcAttack(int ticks, MobCheckPlugin.PrayerStyle style, String npcName, NPC npc, boolean isManticore)
	{
		return new MobCheckPlugin.AttackState(ticks, ticks, style, npcName, npc, isManticore, MobCheckPlugin.THREAT_MEDIUM);
	}

	@Test
	public void testRenderAttackingNpcHullAndTickText()
	{
		NPC npc = mock(NPC.class);
		when(npc.getIndex()).thenReturn(42);
		when(npc.isDead()).thenReturn(false);
		when(npc.getLogicalHeight()).thenReturn(150);
		when(npc.getLocalLocation()).thenReturn(new LocalPoint(1000, 2000, 0));

		Shape hull = new Rectangle2D.Double(10, 10, 50, 50);
		when(npc.getConvexHull()).thenReturn(hull);
		when(npc.getCanvasTextLocation(any(), anyString(), anyInt())).thenReturn(new Point(100, 80));

		MobCheckPlugin.AttackState attack = npcAttack(3, MobCheckPlugin.PrayerStyle.MAGIC, "Jal-Zek", npc, false);
		when(plugin.getActiveAttacks()).thenReturn(List.of(attack));

		worldOverlay.render(graphics);

		// Verified hull drawn and filled
		verify(graphics, times(1)).draw(hull);
		verify(graphics, times(1)).fill(hull);
		// Verified NPC font set BEFORE getCanvasTextLocation computes centering metrics
		InOrder order = inOrder(graphics, npc);
		order.verify(graphics).setFont(any(Font.class));
		order.verify(npc).getCanvasTextLocation(eq(graphics), eq("3t"), anyInt());
		// Verified tick text drawn above NPC
		verify(graphics, times(1)).drawString(eq("3t"), eq(100), eq(80));
		// Verified Graphics2D state restored
		verify(graphics).setStroke(originalStroke);
		verify(graphics).setFont(originalFont);
	}

	@Test
	public void testRenderDeadNpcSkipped()
	{
		NPC deadNpc = mock(NPC.class);
		when(deadNpc.getIndex()).thenReturn(99);
		when(deadNpc.isDead()).thenReturn(true);

		MobCheckPlugin.AttackState attack = npcAttack(1, MobCheckPlugin.PrayerStyle.RANGE, "Jal-Xil", deadNpc, false);
		when(plugin.getActiveAttacks()).thenReturn(List.of(attack));

		worldOverlay.render(graphics);

		verify(deadNpc, never()).getConvexHull();
	}

	@Test
	public void testRenderDeduplicatesMultipleAttacksFromSameNpc()
	{
		NPC npc = mock(NPC.class);
		when(npc.getIndex()).thenReturn(50);
		when(npc.isDead()).thenReturn(false);
		when(npc.getLogicalHeight()).thenReturn(100);
		when(npc.getLocalLocation()).thenReturn(new LocalPoint(500, 500, 0));

		Shape hull = new Rectangle2D.Double(0, 0, 20, 20);
		when(npc.getConvexHull()).thenReturn(hull);

		// Two simultaneous attacks from same NPC (e.g. Manticore rapid sequence)
		MobCheckPlugin.AttackState attack1 = npcAttack(1, MobCheckPlugin.PrayerStyle.MAGIC, "Manticore", npc, true);
		MobCheckPlugin.AttackState attack2 = npcAttack(2, MobCheckPlugin.PrayerStyle.RANGE, "Manticore", npc, true);
		when(plugin.getActiveAttacks()).thenReturn(List.of(attack1, attack2));

		worldOverlay.render(graphics);

		// Hull only drawn once despite 2 attacks from the same NPC index
		verify(graphics, times(1)).draw(hull);
	}

	@Test
	public void testRenderTransformedCompositionSize()
	{
		NPC npc = mock(NPC.class);
		when(npc.getIndex()).thenReturn(60);
		when(npc.isDead()).thenReturn(false);
		when(npc.getWorldLocation()).thenReturn(new WorldPoint(50, 50, 0));

		net.runelite.api.WorldView wv = mock(net.runelite.api.WorldView.class);
		when(wv.getPlane()).thenReturn(0);
		when(wv.getBaseX()).thenReturn(0);
		when(wv.getBaseY()).thenReturn(0);
		when(wv.getSizeX()).thenReturn(104);
		when(wv.getSizeY()).thenReturn(104);
		when(client.findWorldViewFromWorldPoint(any())).thenReturn(wv);

		NPCComposition transformed = mock(NPCComposition.class);
		when(transformed.getSize()).thenReturn(3);
		when(npc.getTransformedComposition()).thenReturn(transformed);

		MobCheckPlugin.AttackState attack = npcAttack(1, MobCheckPlugin.PrayerStyle.MAGIC, "Phantom Muspah", npc, false);
		when(plugin.getActiveAttacks()).thenReturn(List.of(attack));

		worldOverlay.render(graphics);

		verify(npc, atLeastOnce()).getTransformedComposition();
		verify(transformed, atLeastOnce()).getSize();
	}

	@Test
	public void testRenderMultiTileCenteringOffset()
	{
		NPC npc = mock(NPC.class);
		when(npc.getIndex()).thenReturn(70);
		when(npc.isDead()).thenReturn(false);
		when(npc.getWorldLocation()).thenReturn(new WorldPoint(20, 30, 0));

		net.runelite.api.WorldView wv = mock(net.runelite.api.WorldView.class);
		when(wv.getPlane()).thenReturn(0);
		when(wv.getBaseX()).thenReturn(0);
		when(wv.getBaseY()).thenReturn(0);
		when(wv.getSizeX()).thenReturn(104);
		when(wv.getSizeY()).thenReturn(104);
		when(client.findWorldViewFromWorldPoint(any())).thenReturn(wv);

		NPCComposition comp = mock(NPCComposition.class);
		when(comp.getSize()).thenReturn(5);
		when(npc.getComposition()).thenReturn(comp);

		MobCheckPlugin.AttackState attack = npcAttack(2, MobCheckPlugin.PrayerStyle.MAGIC, "JalTok-Jad", npc, false);
		when(plugin.getActiveAttacks()).thenReturn(List.of(attack));

		worldOverlay.render(graphics);

		verify(comp, atLeastOnce()).getSize();
	}
}
