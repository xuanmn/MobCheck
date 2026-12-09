package com.mob_check;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javax.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.inject.Provides;

import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.Prayer;
import net.runelite.api.Projectile;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.api.gameval.SpriteID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "Mob Check",
	description = "Dynamic PvM Priority Prayer Helper specialized for Inferno and Fortis Colosseum",
	tags = {"pvm", "prayer", "dynamic", "projectiles", "inferno", "colosseum", "combat", "helper"}
)
public class MobCheckPlugin extends Plugin
{
	private static final Logger log = LoggerFactory.getLogger(MobCheckPlugin.class);

	// ==========================================
	// Projectile ID Constants (gameval.SpotanimID)
	// ==========================================
	public static final class ProjectileID
	{
		// Inferno
		public static final int JAL_ZEK_MAGIC = SpotanimID.INFERNO_ZEK_PROJECTILE;
		public static final int JAL_AKREK_MEJ_MAGIC = SpotanimID.INFERNO_BABYSPLITTER_MAGE;
		public static final int JAL_XIL_RANGE = SpotanimID.INFERNO_XIL_PROJECTILE;
		public static final int JAL_AKREK_XIL_RANGE = SpotanimID.INFERNO_BABYSPLITTER_RANGE;
		public static final int JAL_AK_MAGIC = SpotanimID.INFERNO_SPLITTER_MAGE;
		public static final int JAL_AK_RANGE = SpotanimID.INFERNO_SPLITTER_RANGE;
		public static final int JAL_MEJRAH_RANGE = SpotanimID.INFERNO_HARPIE_PROJ;
		public static final int JALTOK_JAD_MAGIC = SpotanimID.TZHAAR_FIRE_SPIT_TRAVEL;

		// Fortis Colosseum
		public static final int JAVELIN_COLOSSUS_RANGE = SpotanimID.NPC_COLOSSI_JAVELIN_01_SPEARHEAD;
		public static final int JAVELIN_COLOSSUS_RANGE_SLOW = SpotanimID.NPC_COLOSSI_JAVELIN_01_SPEARHEAD_FIRE_SLOW;
		public static final int JAVELIN_COLOSSUS_RANGE_FAST = SpotanimID.NPC_COLOSSI_JAVELIN_01_SPEARHEAD_FIRE_FAST;
		public static final int MANTICORE_MAGIC = SpotanimID.VFX_MANTICORE_01_PROJECTILE_MAGIC_01;
		public static final int MANTICORE_RANGE = SpotanimID.VFX_MANTICORE_01_PROJECTILE_RANGED_01;
		public static final int MANTICORE_MELEE = SpotanimID.VFX_MANTICORE_01_PROJECTILE_MELEE_01;
		public static final int SERPENT_SHAMAN_MAGIC = SpotanimID.WATERSURGE_TRAVEL;
		public static final int FREMENNIK_ARCHER_RANGE = SpotanimID.RUNE_ARROW_TRAVEL;

		// Additional Bosses
		public static final int ZULRAH_MAGIC = SpotanimID.SNAKEBOSS_FIREBALL;
		public static final int ZULRAH_RANGE = SpotanimID.SNAKEBOSS_ORB;
		public static final int VORKATH_MAGIC = SpotanimID.VORKATH_MAGIC_TRAVEL;
		public static final int VORKATH_RANGE = SpotanimID.VORKATH_RANGED_TRAVEL;
		public static final int CERBERUS_MAGIC = SpotanimID.HH_HELLFIRE_BURST;
		public static final int CERBERUS_RANGE = SpotanimID.HH_BONE_BALL_SPIN;
		public static final int HYDRA_MAGIC = SpotanimID.HYDRABOSS_MAGIC_PROJ;
		public static final int HYDRA_RANGE = SpotanimID.HYDRABOSS_RANGED_PROJ;
		public static final int HUNLLEF_MAGIC = SpotanimID.CRYSTAL_HUNLLEF_MAGIC_TRAVEL;
		public static final int HUNLLEF_MAGIC_HM = SpotanimID.CRYSTAL_HUNLLEF_MAGIC_TRAVEL_HM;
		public static final int HUNLLEF_PRAYER = SpotanimID.CRYSTAL_HUNLLEF_PRAYER_TRAVEL;
		public static final int HUNLLEF_PRAYER_HM = SpotanimID.CRYSTAL_HUNLLEF_PRAYER_TRAVEL_HM;
		public static final int HUNLLEF_RANGE = SpotanimID.CRYSTAL_HUNLLEF_RANGE_TRAVEL;
		public static final int HUNLLEF_RANGE_HM = SpotanimID.CRYSTAL_HUNLLEF_RANGE_TRAVEL_HM;
		public static final int DEMONIC_GORILLA_MAGIC = SpotanimID.MM2_GORILLA_SPELL;
		public static final int DEMONIC_GORILLA_RANGE = SpotanimID.MM2_GORILLA_STONE;
		public static final int KRIL_MAGIC = SpotanimID.GODWARS_ZAMORAK_MAGIC_ATTACK_PROJ;
		public static final int MUSPAH_MAGIC = SpotanimID.PROJECTILE_MUSPAH_ATTACK_MAGIC_01;
		public static final int MUSPAH_RANGE = SpotanimID.PROJECTILE_MUSPAH_ATTACK_RANGED_01;
		public static final int TORMENTED_DEMON_MAGIC = SpotanimID.LUC2_UNDEAD_DEMON_FIREBALL_PROJ;
		public static final int TORMENTED_DEMON_RANGE = SpotanimID.LUC2_RIB_BONE_SHARD_PROJECTILE;

		// Dagannoth Kings
		public static final int DAGANNOTH_PRIME_MAGIC = SpotanimID.WATERWAVE_TRAVEL;
		public static final int DAGANNOTH_SUPREME_RANGE = SpotanimID.DAGANNOTH_SPINE_SPOTANIM_TRAVEL;
		public static final int DAGANNOTH_SUPREME_RANGE_2 = SpotanimID.DAGANNOTH_SPINE_SPOTANIM_TRAVEL2;

		private ProjectileID() {}
	}

	// ==========================================
	// Animation ID Constants (gameval.AnimationID)
	// ==========================================
	public static final class AnimationID
	{
		// Inferno
		public static final int JAL_IMKOT_MELEE = net.runelite.api.gameval.AnimationID.JALIMKOT_ATTACK;
		public static final int JAL_ZEK_MELEE = net.runelite.api.gameval.AnimationID.JALAKXIL_ATTACK_MELEE;
		public static final int JAL_XIL_MELEE = net.runelite.api.gameval.AnimationID.JALXIL_ATTACK_MELEE;
		public static final int JAL_AK_MELEE = net.runelite.api.gameval.AnimationID.JALAK_ATTACK_MELEE;
		public static final int JALTOK_JAD_MELEE = net.runelite.api.gameval.AnimationID.JALTOKJAD_ATTACK_MELEE;
		public static final int JALTOK_JAD_MAGIC = net.runelite.api.gameval.AnimationID.JALTOKJAD_ATTACK_MAGIC;
		public static final int JALTOK_JAD_RANGE = net.runelite.api.gameval.AnimationID.JALTOKJAD_ATTACK_RANGED;

		// Fortis Colosseum
		public static final int JAGUAR_WARRIOR_MELEE = net.runelite.api.gameval.AnimationID.NPC_JAGUAR_RANGER_CLAWS_ATTACK;
		public static final int MINOTAUR_MELEE = net.runelite.api.gameval.AnimationID.NPC_MINOTAUR_BOSS_ATTACK_MELEE;
		public static final int FREMENNIK_BERSERKER_MELEE = net.runelite.api.gameval.AnimationID.NPC_FREMENNIK_WARBANDER_MELEE_HUMAN_SWORD_STAB;
		public static final int FREMENNIK_SEER_MAGIC = net.runelite.api.gameval.AnimationID.NPC_FREMENNIK_WARBANDER_MAGE_ZAROS_VERTICAL_CASTING_WALKMERGE;
		public static final int SHOCKWAVE_COLOSSUS_MAGIC = net.runelite.api.gameval.AnimationID.NPC_COLOSSI_SHOCKWAVE_01_CLAPATTACK;

		// Additional Bosses & Slayer
		public static final int ABYSSAL_DEMON_MELEE = net.runelite.api.gameval.AnimationID.ABYSSAL_ATTACK;
		public static final int BLOODVELD_MELEE = net.runelite.api.gameval.AnimationID.BLOODVELD_ATTACK;
		public static final int ZILYANA_MELEE = net.runelite.api.gameval.AnimationID.GODWARS_SARADOMIN_ATTACK;
		public static final int ZILYANA_MAGIC = net.runelite.api.gameval.AnimationID.GODWARS_SARADOMIN_MAGIC_ATTACK;
		public static final int GRAARDOR_MELEE = net.runelite.api.gameval.AnimationID.GODWARS_BANDOS_ATTACK;
		public static final int KRIL_MELEE = net.runelite.api.gameval.AnimationID.GODWARS_ZAMORAK_ATTACK;
		public static final int CERBERUS_BITE = net.runelite.api.gameval.AnimationID.CERBERUS_BITE;
		public static final int DEMONIC_GORILLA_MELEE = net.runelite.api.gameval.AnimationID.DEMONIC_GORILLA_PUNCH;
		public static final int MUSPAH_MELEE_ATTACK = net.runelite.api.gameval.AnimationID.NPC_MUSPAH_ATTACK_MELEE_01;
		public static final int TORMENTED_DEMON_MELEE = net.runelite.api.gameval.AnimationID.LUC2_UNDEAD_DEMON_MELEE;
		public static final int DAGANNOTH_REX_MELEE = net.runelite.api.gameval.AnimationID.DAGANNOTH_MEGANOTH_ATTACK_MELEE;

		private AnimationID() {}
	}

	// ==========================================
	// Region IDs (for gating generic projectile IDs)
	// ==========================================
	// Fortis Colosseum region IDs
	static final Set<Integer> COLOSSEUM_REGION_IDS = Set.of(7216, 7472);

	// Waterbirth Island Dungeon / Dagannoth Kings Lair
	static final Set<Integer> DAGANNOTH_KINGS_REGION_IDS = Set.of(11588, 11589);

	@Inject
	private Client client;

	@Inject
	private MobCheckConfig config;

	@Inject
	private MobCheckOverlay overlay;

	@Inject
	private MobCheckHudOverlay hudOverlay;

	@Inject
	private MobCheckPrayerWidgetOverlay prayerWidgetOverlay;

	@Inject
	private MobCheckWorldOverlay worldOverlay;

	@Inject
	private OverlayManager overlayManager;

	public enum PrayerStyle
	{
		MAGIC("Pray Magic", Prayer.PROTECT_FROM_MAGIC, SpriteID.Prayeron.PROTECT_FROM_MAGIC, InterfaceID.Prayerbook.PRAYER17, new Color(0, 200, 255), new Color(0, 200, 255, 35), new Color(0, 200, 255, 25)),
		RANGE("Pray Range", Prayer.PROTECT_FROM_MISSILES, SpriteID.Prayeron.PROTECT_FROM_MISSILES, InterfaceID.Prayerbook.PRAYER18, new Color(0, 255, 100), new Color(0, 255, 100, 35), new Color(0, 255, 100, 25)),
		MELEE("Pray Melee", Prayer.PROTECT_FROM_MELEE, SpriteID.Prayeron.PROTECT_FROM_MELEE, InterfaceID.Prayerbook.PRAYER19, new Color(255, 110, 0), new Color(255, 110, 0, 35), new Color(255, 110, 0, 25));

		private final String displayName;
		private final Prayer prayer;
		private final int spriteId;
		private final int componentId;
		private final Color color;
		private final Color tileFillColor;
		private final Color hullFillColor;

		PrayerStyle(String displayName, Prayer prayer, int spriteId, int componentId, Color color, Color tileFillColor, Color hullFillColor)
		{
			this.displayName = displayName;
			this.prayer = prayer;
			this.spriteId = spriteId;
			this.componentId = componentId;
			this.color = color;
			this.tileFillColor = tileFillColor;
			this.hullFillColor = hullFillColor;
		}

		public String getDisplayName()
		{
			return displayName;
		}

		public Prayer getPrayer()
		{
			return prayer;
		}

		public int getSpriteId()
		{
			return spriteId;
		}

		public int getComponentId()
		{
			return componentId;
		}

		public Color getColor()
		{
			return color;
		}

		public Color getTileFillColor()
		{
			return tileFillColor;
		}

		public Color getHullFillColor()
		{
			return hullFillColor;
		}
	}

	public static final int THREAT_LOW = 1;
	public static final int THREAT_MEDIUM = 2;
	public static final int THREAT_HIGH = 3;
	public static final int THREAT_CRITICAL = 4;

	public static class AttackState
	{
		public int ticks;
		public final int initialTicks;
		public final PrayerStyle prayerStyle;
		public final String npcName;
		public final NPC sourceNpc;
		public final boolean isManticoreCombo;
		public final int threatWeight;

		public AttackState(int ticks, PrayerStyle prayerStyle, String npcName)
		{
			this(ticks, ticks, prayerStyle, npcName, null, false, THREAT_MEDIUM);
		}

		public AttackState(int ticks, int initialTicks, PrayerStyle prayerStyle, String npcName, NPC sourceNpc, boolean isManticoreCombo)
		{
			this(ticks, initialTicks, prayerStyle, npcName, sourceNpc, isManticoreCombo, THREAT_MEDIUM);
		}

		public AttackState(int ticks, int initialTicks, PrayerStyle prayerStyle, String npcName, NPC sourceNpc, boolean isManticoreCombo, int threatWeight)
		{
			this.ticks = ticks;
			this.initialTicks = Math.max(initialTicks, ticks);
			this.prayerStyle = prayerStyle != null ? prayerStyle : PrayerStyle.MAGIC;
			this.npcName = npcName;
			this.sourceNpc = sourceNpc;
			this.isManticoreCombo = isManticoreCombo;
			this.threatWeight = threatWeight;
		}

		/**
		 * Returns the display name for this attack's prayer style.
		 */
		public String getStyleDisplayName()
		{
			return prayerStyle.getDisplayName();
		}
	}

	public static final class ProjectileInfo
	{
		private final PrayerStyle prayerStyle;
		private final String name;
		private final int threatWeight;

		public ProjectileInfo(PrayerStyle prayerStyle, String name)
		{
			this(prayerStyle, name, THREAT_CRITICAL);
		}

		public ProjectileInfo(PrayerStyle prayerStyle, String name, int threatWeight)
		{
			this.prayerStyle = prayerStyle;
			this.name = name;
			this.threatWeight = threatWeight;
		}

		public PrayerStyle getPrayerStyle()
		{
			return prayerStyle;
		}

		public String getName()
		{
			return name;
		}

		public int getThreatWeight()
		{
			return threatWeight;
		}
	}

	public static final class AnimationInfo
	{
		private final PrayerStyle prayerStyle;
		private final int warningTicks;
		private final int threatWeight;

		public AnimationInfo(PrayerStyle prayerStyle, int warningTicks, int threatWeight)
		{
			this.prayerStyle = prayerStyle;
			this.warningTicks = warningTicks;
			this.threatWeight = threatWeight;
		}

		public PrayerStyle getPrayerStyle()
		{
			return prayerStyle;
		}

		public int getWarningTicks()
		{
			return warningTicks;
		}

		public int getThreatWeight()
		{
			return threatWeight;
		}
	}

	private static final String[] TICK_STRINGS = new String[31];
	static
	{
		for (int i = 0; i < TICK_STRINGS.length; i++)
		{
			TICK_STRINGS[i] = i + "t";
		}
	}

	public static String formatTicks(int ticks)
	{
		if (ticks >= 0 && ticks < TICK_STRINGS.length)
		{
			return TICK_STRINGS[ticks];
		}
		return ticks + "t";
	}

	private static final Comparator<AttackState> ATTACK_COMPARATOR = Comparator
		.comparingInt((AttackState a) -> a.ticks)
		.thenComparing(Comparator.comparingInt((AttackState a) -> a.threatWeight).reversed());
	private final Map<Integer, AttackState> npcAnimationAttacks = new LinkedHashMap<>();
	private PrayerStyle lastPriorityPrayer = null;

	// #1: Cached attack list — rebuilt once per game tick
	private volatile List<AttackState> cachedAttacks = Collections.emptyList();

	// #2: Tracks the initial tick count for each projectile (keyed by identity hash)
	private final Map<Integer, Integer> projectileInitialTicks = new HashMap<>();

	// Reusable set buffers for per-tick projectile processing to avoid heap allocations
	private final Set<Projectile> seenProjectiles = new HashSet<>();
	private final Set<Integer> aliveProjectileHashes = new HashSet<>();

	// Comprehensive projectile mappings: projectile ID -> ProjectileInfo(PrayerStyle, NPC name, threatWeight)
	private static final Map<Integer, ProjectileInfo> PROJECTILE_INFO = Map.ofEntries(
		// === INFERNO ===
		projEntry(ProjectileID.JAL_ZEK_MAGIC, PrayerStyle.MAGIC, "Jal-Zek", THREAT_CRITICAL),
		projEntry(ProjectileID.JAL_AKREK_MEJ_MAGIC, PrayerStyle.MAGIC, "Jal-AkRek-Mej", THREAT_LOW),
		projEntry(ProjectileID.JAL_XIL_RANGE, PrayerStyle.RANGE, "Jal-Xil", THREAT_HIGH),
		projEntry(ProjectileID.JAL_AKREK_XIL_RANGE, PrayerStyle.RANGE, "Jal-AkRek-Xil", THREAT_LOW),
		projEntry(ProjectileID.JAL_AK_MAGIC, PrayerStyle.MAGIC, "Jal-Ak (Magic)", THREAT_MEDIUM),
		projEntry(ProjectileID.JAL_AK_RANGE, PrayerStyle.RANGE, "Jal-Ak (Range)", THREAT_MEDIUM),
		projEntry(ProjectileID.JAL_MEJRAH_RANGE, PrayerStyle.RANGE, "Jal-MejRah", THREAT_LOW),
		projEntry(ProjectileID.JALTOK_JAD_MAGIC, PrayerStyle.MAGIC, "JalTok-Jad (Magic)", THREAT_CRITICAL),
		// === FORTIS COLOSSEUM ===
		projEntry(ProjectileID.JAVELIN_COLOSSUS_RANGE, PrayerStyle.RANGE, "Javelin Colossus", THREAT_CRITICAL),
		projEntry(ProjectileID.JAVELIN_COLOSSUS_RANGE_SLOW, PrayerStyle.RANGE, "Javelin Colossus", THREAT_CRITICAL),
		projEntry(ProjectileID.JAVELIN_COLOSSUS_RANGE_FAST, PrayerStyle.RANGE, "Javelin Colossus", THREAT_CRITICAL),
		projEntry(ProjectileID.MANTICORE_MAGIC, PrayerStyle.MAGIC, "Manticore (Magic)", THREAT_CRITICAL),
		projEntry(ProjectileID.MANTICORE_RANGE, PrayerStyle.RANGE, "Manticore (Range)", THREAT_CRITICAL),
		projEntry(ProjectileID.MANTICORE_MELEE, PrayerStyle.MELEE, "Manticore (Melee)", THREAT_CRITICAL),
		// Note: Fremennik Archer (15) and Serpent Shaman Water Surge (1459) are generic engine IDs.
		// They are only matched inside Colosseum regions — see COLOSSEUM_ONLY_PROJECTILE_INFO.
		// === ADDITIONAL BOSSES ===
		projEntry(ProjectileID.ZULRAH_MAGIC, PrayerStyle.MAGIC, "Zulrah", THREAT_CRITICAL),
		projEntry(ProjectileID.ZULRAH_RANGE, PrayerStyle.RANGE, "Zulrah", THREAT_CRITICAL),
		projEntry(ProjectileID.VORKATH_MAGIC, PrayerStyle.MAGIC, "Vorkath", THREAT_CRITICAL),
		projEntry(ProjectileID.VORKATH_RANGE, PrayerStyle.RANGE, "Vorkath", THREAT_CRITICAL),
		projEntry(ProjectileID.CERBERUS_MAGIC, PrayerStyle.MAGIC, "Cerberus", THREAT_CRITICAL),
		projEntry(ProjectileID.CERBERUS_RANGE, PrayerStyle.RANGE, "Cerberus", THREAT_CRITICAL),
		projEntry(ProjectileID.HYDRA_MAGIC, PrayerStyle.MAGIC, "Alchemical Hydra", THREAT_CRITICAL),
		projEntry(ProjectileID.HYDRA_RANGE, PrayerStyle.RANGE, "Alchemical Hydra", THREAT_CRITICAL),
		projEntry(ProjectileID.HUNLLEF_MAGIC, PrayerStyle.MAGIC, "Hunllef", THREAT_CRITICAL),
		projEntry(ProjectileID.HUNLLEF_MAGIC_HM, PrayerStyle.MAGIC, "Corrupted Hunllef", THREAT_CRITICAL),
		projEntry(ProjectileID.HUNLLEF_PRAYER, PrayerStyle.MAGIC, "Hunllef (Prayer)", THREAT_CRITICAL),
		projEntry(ProjectileID.HUNLLEF_PRAYER_HM, PrayerStyle.MAGIC, "Corrupted Hunllef (Prayer)", THREAT_CRITICAL),
		projEntry(ProjectileID.HUNLLEF_RANGE, PrayerStyle.RANGE, "Hunllef", THREAT_CRITICAL),
		projEntry(ProjectileID.HUNLLEF_RANGE_HM, PrayerStyle.RANGE, "Corrupted Hunllef", THREAT_CRITICAL),
		projEntry(ProjectileID.DEMONIC_GORILLA_MAGIC, PrayerStyle.MAGIC, "Demonic Gorilla", THREAT_CRITICAL),
		projEntry(ProjectileID.DEMONIC_GORILLA_RANGE, PrayerStyle.RANGE, "Demonic Gorilla", THREAT_CRITICAL),
		projEntry(ProjectileID.KRIL_MAGIC, PrayerStyle.MAGIC, "K'ril Tsutsaroth", THREAT_CRITICAL),
		projEntry(ProjectileID.MUSPAH_MAGIC, PrayerStyle.MAGIC, "Phantom Muspah (Magic)", THREAT_CRITICAL),
		projEntry(ProjectileID.MUSPAH_RANGE, PrayerStyle.RANGE, "Phantom Muspah (Range)", THREAT_CRITICAL),
		projEntry(ProjectileID.TORMENTED_DEMON_MAGIC, PrayerStyle.MAGIC, "Tormented Demon (Magic)", THREAT_CRITICAL),
		projEntry(ProjectileID.TORMENTED_DEMON_RANGE, PrayerStyle.RANGE, "Tormented Demon (Range)", THREAT_CRITICAL),
		projEntry(ProjectileID.DAGANNOTH_SUPREME_RANGE, PrayerStyle.RANGE, "Dagannoth Supreme", THREAT_HIGH),
		projEntry(ProjectileID.DAGANNOTH_SUPREME_RANGE_2, PrayerStyle.RANGE, "Dagannoth Supreme", THREAT_HIGH)
	);

	private static Map.Entry<Integer, ProjectileInfo> projEntry(int id, PrayerStyle style, String name, int threatWeight)
	{
		return Map.entry(id, new ProjectileInfo(style, name, threatWeight));
	}

	// Region-gated projectile mappings (only active in specific regions)
	private static final Map<Integer, ProjectileInfo> COLOSSEUM_ONLY_PROJECTILE_INFO = Map.of(
		ProjectileID.FREMENNIK_ARCHER_RANGE, new ProjectileInfo(PrayerStyle.RANGE, "Archer", THREAT_MEDIUM),
		ProjectileID.SERPENT_SHAMAN_MAGIC, new ProjectileInfo(PrayerStyle.MAGIC, "Serpent Shaman", THREAT_CRITICAL)
	);

	private static final Map<Integer, ProjectileInfo> DAGANNOTH_KINGS_ONLY_PROJECTILE_INFO = Map.of(
		ProjectileID.DAGANNOTH_PRIME_MAGIC, new ProjectileInfo(PrayerStyle.MAGIC, "Dagannoth Prime", THREAT_CRITICAL)
	);

	// Comprehensive animation mappings (for Melee and non-projectile telegraphed attacks)
	private static final Map<Integer, AnimationInfo> ATTACK_ANIMATIONS = Map.ofEntries(
		// === INFERNO ANIMATIONS ===
		animEntry(AnimationID.JAL_IMKOT_MELEE, PrayerStyle.MELEE, 4, THREAT_HIGH),
		animEntry(AnimationID.JAL_ZEK_MELEE, PrayerStyle.MELEE, 4, THREAT_CRITICAL),
		animEntry(AnimationID.JAL_XIL_MELEE, PrayerStyle.MELEE, 4, THREAT_HIGH),
		animEntry(AnimationID.JAL_AK_MELEE, PrayerStyle.MELEE, 4, THREAT_MEDIUM),
		animEntry(AnimationID.JALTOK_JAD_MELEE, PrayerStyle.MELEE, 4, THREAT_CRITICAL),
		animEntry(AnimationID.JALTOK_JAD_MAGIC, PrayerStyle.MAGIC, 4, THREAT_CRITICAL),
		animEntry(AnimationID.JALTOK_JAD_RANGE, PrayerStyle.RANGE, 4, THREAT_CRITICAL),
		// === FORTIS COLOSSEUM ANIMATIONS ===
		animEntry(AnimationID.JAGUAR_WARRIOR_MELEE, PrayerStyle.MELEE, 4, THREAT_HIGH),
		animEntry(AnimationID.MINOTAUR_MELEE, PrayerStyle.MELEE, 4, THREAT_CRITICAL),
		animEntry(AnimationID.FREMENNIK_BERSERKER_MELEE, PrayerStyle.MELEE, 4, THREAT_MEDIUM),
		animEntry(AnimationID.FREMENNIK_SEER_MAGIC, PrayerStyle.MAGIC, 4, THREAT_MEDIUM),
		animEntry(AnimationID.SHOCKWAVE_COLOSSUS_MAGIC, PrayerStyle.MAGIC, 4, THREAT_CRITICAL),
		// === ADDITIONAL BOSS & SLAYER ANIMATIONS ===
		animEntry(AnimationID.ABYSSAL_DEMON_MELEE, PrayerStyle.MELEE, 4, THREAT_LOW),
		animEntry(AnimationID.BLOODVELD_MELEE, PrayerStyle.MELEE, 4, THREAT_LOW),
		animEntry(AnimationID.ZILYANA_MELEE, PrayerStyle.MELEE, 2, THREAT_CRITICAL),
		animEntry(AnimationID.ZILYANA_MAGIC, PrayerStyle.MAGIC, 2, THREAT_CRITICAL),
		animEntry(AnimationID.GRAARDOR_MELEE, PrayerStyle.MELEE, 6, THREAT_CRITICAL),
		animEntry(AnimationID.KRIL_MELEE, PrayerStyle.MELEE, 6, THREAT_CRITICAL),
		animEntry(AnimationID.CERBERUS_BITE, PrayerStyle.MELEE, 6, THREAT_CRITICAL),
		animEntry(AnimationID.DEMONIC_GORILLA_MELEE, PrayerStyle.MELEE, 5, THREAT_CRITICAL),
		animEntry(AnimationID.MUSPAH_MELEE_ATTACK, PrayerStyle.MELEE, 6, THREAT_CRITICAL),
		animEntry(AnimationID.TORMENTED_DEMON_MELEE, PrayerStyle.MELEE, 4, THREAT_CRITICAL),
		animEntry(AnimationID.DAGANNOTH_REX_MELEE, PrayerStyle.MELEE, 4, THREAT_HIGH)
	);

	private static Map.Entry<Integer, AnimationInfo> animEntry(int animId, PrayerStyle prayerStyle, int warningTicks, int threatWeight)
	{
		return Map.entry(animId, new AnimationInfo(prayerStyle, warningTicks, threatWeight));
	}

	@Provides
	MobCheckConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(MobCheckConfig.class);
	}

	@Override
	protected void startUp()
	{
		npcAnimationAttacks.clear();
		projectileInitialTicks.clear();
		seenProjectiles.clear();
		aliveProjectileHashes.clear();
		cachedAttacks = Collections.emptyList();
		lastPriorityPrayer = null;
		overlayManager.add(overlay);
		overlayManager.add(hudOverlay);
		overlayManager.add(prayerWidgetOverlay);
		overlayManager.add(worldOverlay);
		log.debug("Mob Check plugin started");
	}

	@Override
	protected void shutDown()
	{
		npcAnimationAttacks.clear();
		projectileInitialTicks.clear();
		seenProjectiles.clear();
		aliveProjectileHashes.clear();
		cachedAttacks = Collections.emptyList();
		lastPriorityPrayer = null;
		overlayManager.remove(overlay);
		overlayManager.remove(hudOverlay);
		overlayManager.remove(prayerWidgetOverlay);
		overlayManager.remove(worldOverlay);
		log.debug("Mob Check plugin stopped");
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		NPC npc = event.getNpc();
		if (npc != null)
		{
			npcAnimationAttacks.remove(npc.getIndex());
		}
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event)
	{
		if (!(event.getActor() instanceof NPC))
		{
			return;
		}

		NPC npc = (NPC) event.getActor();
		Player localPlayer = client.getLocalPlayer();
		if (localPlayer == null || npc.getInteracting() != localPlayer)
		{
			return;
		}

		int anim = npc.getAnimation();
		AnimationInfo animInfo = ATTACK_ANIMATIONS.get(anim);
		if (animInfo != null)
		{
			int warningTicks = animInfo.getWarningTicks();
			String name = npc.getName() != null ? npc.getName() : "Enemy";
			npcAnimationAttacks.put(npc.getIndex(), new AttackState(
				warningTicks,
				warningTicks,
				animInfo.getPrayerStyle(),
				name,
				npc,
				false,
				animInfo.getThreatWeight()
			));
			log.debug("Attack animation registered: {} (style={}, anim={}, ticks={})", name, animInfo.getPrayerStyle(), anim, warningTicks);
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		if (state == GameState.LOGGING_IN || state == GameState.HOPPING || state == GameState.LOGIN_SCREEN)
		{
			npcAnimationAttacks.clear();
			projectileInitialTicks.clear();
			seenProjectiles.clear();
			aliveProjectileHashes.clear();
			cachedAttacks = Collections.emptyList();
			lastPriorityPrayer = null;
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		// #3: Countdown active animation-tracked attacks — remove if NPC died or when ticks go below 0
		// so the warning stays visible at 0t (the impact tick)
		npcAnimationAttacks.entrySet().removeIf(entry -> {
			AttackState attack = entry.getValue();
			if (attack.sourceNpc != null && attack.sourceNpc.isDead())
			{
				return true;
			}
			attack.ticks--;
			return attack.ticks < 0;
		});

		// #1: Rebuild and cache the attack list once per tick
		cachedAttacks = buildActiveAttacks();

		// Sound alert on priority change or emergency wrong-prayer warning
		Optional<AttackState> priorityOpt = getPriorityAttack();
		if (priorityOpt.isPresent())
		{
			AttackState priority = priorityOpt.get();
			boolean isProtected = isPrayerProtected(priority.prayerStyle);
			boolean styleChanged = (priority.prayerStyle != lastPriorityPrayer);
			if (styleChanged && (!config.onlyAlertWhenUnprotected() || !isProtected))
			{
				playAlertSound(priority.prayerStyle);
			}
			lastPriorityPrayer = priority.prayerStyle;

			// Emergency audio cue if unprotected within configured warning threshold
			if (config.playWrongPrayerAlert() && priority.ticks <= config.warningThreshold() && !isProtected)
			{
				client.playSoundEffect(config.wrongPrayerSoundId());
			}
		}
		else
		{
			lastPriorityPrayer = null;
		}
	}

	private void playAlertSound(PrayerStyle style)
	{
		if (!config.playSoundAlert() || style == null)
		{
			return;
		}

		int soundId;
		switch (style)
		{
			case MAGIC:
				soundId = config.magicSoundId();
				break;
			case RANGE:
				soundId = config.rangeSoundId();
				break;
			case MELEE:
				soundId = config.meleeSoundId();
				break;
			default:
				// Unreachable — PrayerStyle only has MAGIC, RANGE, MELEE
				soundId = config.magicSoundId();
				break;
		}

		client.playSoundEffect(soundId);
	}

	@SuppressWarnings("deprecation")
	public boolean isPrayerProtected(PrayerStyle style)
	{
		if (client == null || style == null)
		{
			return false;
		}
		return client.isPrayerActive(style.getPrayer());
	}

	/**
	 * Returns the cached attack list from the most recent game tick.
	 * This list is rebuilt once per tick in onGameTick() to ensure consistent
	 * state across all overlays rendering on the same frame.
	 */
	public List<AttackState> getActiveAttacks()
	{
		return cachedAttacks;
	}

	public Optional<AttackState> getPriorityAttack()
	{
		List<AttackState> attacks = getActiveAttacks();
		return attacks.isEmpty() ? Optional.empty() : Optional.of(attacks.get(0));
	}

	@SuppressWarnings("deprecation")
	private int[] getPlayerMapRegions()
	{
		if (client == null)
		{
			return null;
		}
		int[] regions = null;
		try
		{
			if (client.getTopLevelWorldView() != null)
			{
				regions = client.getTopLevelWorldView().getMapRegions();
			}
		}
		catch (NoSuchMethodError | Exception ignored)
		{
		}
		if (regions == null)
		{
			regions = client.getMapRegions();
		}
		return regions;
	}

	static boolean matchesAnyRegion(int[] playerRegions, Set<Integer> targetRegions)
	{
		if (playerRegions == null || targetRegions == null || targetRegions.isEmpty())
		{
			return false;
		}
		for (int region : playerRegions)
		{
			if (targetRegions.contains(region))
			{
				return true;
			}
		}
		return false;
	}

	/**
	 * Resolves both the prayer style and NPC name for a projectile ID in a single lookup,
	 * considering region-gated IDs. Returns null if the projectile is not recognized.
	 * Region booleans are passed in to avoid redundant region checks per projectile.
	 */
	private ProjectileInfo resolveProjectile(int projectileId, boolean inColosseum, boolean inDagKings)
	{
		ProjectileInfo info = PROJECTILE_INFO.get(projectileId);
		if (info != null)
		{
			return info;
		}

		// Check region-gated projectiles (Fremennik Warband arrows/spells)
		if (inColosseum)
		{
			ProjectileInfo colosseumInfo = COLOSSEUM_ONLY_PROJECTILE_INFO.get(projectileId);
			if (colosseumInfo != null)
			{
				return colosseumInfo;
			}
		}

		// Check region-gated Dagannoth Kings projectiles (Water Wave 162)
		if (inDagKings)
		{
			ProjectileInfo dkInfo = DAGANNOTH_KINGS_ONLY_PROJECTILE_INFO.get(projectileId);
			if (dkInfo != null)
			{
				return dkInfo;
			}
		}

		return null;
	}

	/**
	 * Builds the full active attack list from live projectiles and melee attack tracking.
	 * Called once per game tick. Handles projectile deduplication and initialTicks caching.
	 */
	private List<AttackState> buildActiveAttacks()
	{
		List<AttackState> attacks = new ArrayList<>();
		Player localPlayer = client.getLocalPlayer();

		// #5: Track seen projectiles for deduplication within this tick (reusing buffer)
		seenProjectiles.clear();

		// #2: Track which projectile identity hashes are still alive to prune stale entries (reusing buffer)
		aliveProjectileHashes.clear();

		// Cache region checks once per tick to avoid redundant calls per projectile
		int[] mapRegions = getPlayerMapRegions();
		boolean inColosseum = matchesAnyRegion(mapRegions, COLOSSEUM_REGION_IDS);
		boolean inDagKings = matchesAnyRegion(mapRegions, DAGANNOTH_KINGS_REGION_IDS);

		// Gather active projectiles targeting the player
		if (localPlayer != null && client.getProjectiles() != null)
		{
			for (Projectile projectile : client.getProjectiles())
			{
				if (projectile.getTargetActor() != localPlayer)
				{
					continue;
				}

				// #5: Skip duplicate projectile references
				if (!seenProjectiles.add(projectile))
				{
					continue;
				}

				int id = projectile.getId();
				ProjectileInfo projInfo = resolveProjectile(id, inColosseum, inDagKings);
				PrayerStyle prayerStyle = projInfo != null ? projInfo.getPrayerStyle() : null;
				String resolvedName = projInfo != null ? projInfo.getName() : null;
				int threatWeight = projInfo != null ? projInfo.getThreatWeight() : THREAT_LOW;
				if (prayerStyle == null && config.trackUnknownProjectiles())
				{
					prayerStyle = PrayerStyle.MAGIC;
				}

				if (prayerStyle != null)
				{
					int ticksRemaining = (projectile.getRemainingCycles() + 29) / 30;
					if (ticksRemaining > 0)
					{
						String sourceName = null;
						NPC sourceNpc = null;
						Actor source = projectile.getSourceActor();
						if (source instanceof NPC)
						{
							sourceNpc = (NPC) source;
							sourceName = sourceNpc.getName();
						}
						else if (source != null && source.getName() != null)
						{
							sourceName = source.getName();
						}

						if (sourceName == null)
						{
							sourceName = resolvedName != null ? resolvedName : "Incoming Projectile";
						}

						// #2: Cache initialTicks on first sight of this projectile
						int projHash = System.identityHashCode(projectile);
						aliveProjectileHashes.add(projHash);
						int initialTicks = projectileInitialTicks.computeIfAbsent(projHash, k -> ticksRemaining);

						boolean isManticore = (id == ProjectileID.MANTICORE_MAGIC || id == ProjectileID.MANTICORE_RANGE || id == ProjectileID.MANTICORE_MELEE);
						attacks.add(new AttackState(
							ticksRemaining,
							initialTicks,
							prayerStyle,
							sourceName,
							sourceNpc,
							isManticore,
							threatWeight
						));
					}
				}
			}
		}

		// #2: Prune stale entries from the initialTicks cache
		projectileInitialTicks.keySet().retainAll(aliveProjectileHashes);

		// Gather active animation-tracked threats (skip dead NPCs)
		for (AttackState animAttack : npcAnimationAttacks.values())
		{
			if (animAttack.sourceNpc == null || !animAttack.sourceNpc.isDead())
			{
				attacks.add(animAttack);
			}
		}

		// Sort threats by ticks ascending (lowest ticks = nearest impact = highest priority)
		attacks.sort(ATTACK_COMPARATOR);
		return Collections.unmodifiableList(attacks);
	}
}
