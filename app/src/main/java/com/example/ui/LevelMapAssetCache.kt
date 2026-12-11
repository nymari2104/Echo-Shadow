package com.example.ui

import android.content.Context
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal data class MapSpriteSpec(
    val image: ImageBitmap,
    val anchorX: Float,
    val anchorY: Float,
    val diamondRxFrac: Float
)

internal data class SharedCrestSprites(
    val playerCube: ImageBitmap,
    val check: ImageBitmap,
    val lock: ImageBitmap,
    val star: ImageBitmap
)

internal data class World1MapAssets(
    val bgClocktower: ImageBitmap,
    val bgScaffolding: ImageBitmap,
    val bgBelltower: ImageBitmap,
    val fogLayer1: ImageBitmap,
    val fogLayer2: ImageBitmap,
    val unlocked: MapSpriteSpec,
    val completed: MapSpriteSpec,
    val selected: MapSpriteSpec,
    val locked: MapSpriteSpec,
    val ruinCracked: MapSpriteSpec,
    val ruinBroken: MapSpriteSpec,
    val ruinCrumbled: MapSpriteSpec,
    val stairSegment: ImageBitmap,
    val verticalLadder: ImageBitmap
)

internal data class World2MapAssets(
    val bgPortalRing: ImageBitmap,
    val bgPortalPad: ImageBitmap,
    val bgArchMonolith: ImageBitmap,
    val bgSpireMonolith: ImageBitmap,
    val unlocked: MapSpriteSpec,
    val completed: MapSpriteSpec,
    val selected: MapSpriteSpec,
    val locked: MapSpriteSpec
)

/**
 * Process-wide off-main-thread bitmap cache for Level Select 2.5D sprites & backdrops.
 * Decodes all PNG assets on Dispatchers.IO so the first frame and world switches never
 * stall the UI thread or trigger SurfaceSyncGroup timeouts.
 */
internal object LevelMapAssetCache {
    private val decodeMutex = Mutex()

    @Volatile
    private var sharedCrests: SharedCrestSprites? = null

    @Volatile
    private var world1Assets: World1MapAssets? = null

    @Volatile
    private var world2Assets: World2MapAssets? = null

    private fun decodeBitmap(context: Context, @DrawableRes resId: Int): ImageBitmap {
        val options = BitmapFactory.Options().apply {
            inScaled = false
        }
        return BitmapFactory.decodeResource(context.resources, resId, options).asImageBitmap()
    }

    internal suspend fun getSharedCrests(context: Context): SharedCrestSprites {
        sharedCrests?.let { return it }
        return withContext(Dispatchers.IO) {
            decodeMutex.withLock {
                sharedCrests ?: SharedCrestSprites(
                    playerCube = decodeBitmap(context, R.drawable.sprite_crest_player_cube),
                    check = decodeBitmap(context, R.drawable.sprite_crest_check),
                    lock = decodeBitmap(context, R.drawable.sprite_crest_lock),
                    star = decodeBitmap(context, R.drawable.sprite_crest_star)
                ).also { sharedCrests = it }
            }
        }
    }

    internal suspend fun getWorld1Assets(context: Context): World1MapAssets {
        world1Assets?.let { return it }
        return withContext(Dispatchers.IO) {
            decodeMutex.withLock {
                if (world1Assets == null) {
                    val whitePillarBitmap = decodeBitmap(context, R.drawable.sprite_w1_terrace_prop)
                    val whitePillarSpec = MapSpriteSpec(
                        image = whitePillarBitmap,
                        anchorX = 0.4971f,
                        anchorY = 0.1250f,
                        diamondRxFrac = 0.4684f
                    )
                    world1Assets = World1MapAssets(
                        bgClocktower = decodeBitmap(context, R.drawable.sprite_w1_bg_clocktower),
                        bgScaffolding = decodeBitmap(context, R.drawable.sprite_w1_bg_scaffolding),
                        bgBelltower = decodeBitmap(context, R.drawable.sprite_w1_bg_belltower),
                        fogLayer1 = decodeBitmap(context, R.drawable.sprite_w1_fog_layer_1),
                        fogLayer2 = decodeBitmap(context, R.drawable.sprite_w1_fog_layer_2),
                        unlocked = whitePillarSpec,
                        completed = MapSpriteSpec(
                            image = decodeBitmap(context, R.drawable.sprite_w1_pillar_completed),
                            anchorX = 0.4942f,
                            anchorY = 0.1217f,
                            diamondRxFrac = 0.4651f
                        ),
                        selected = MapSpriteSpec(
                            image = decodeBitmap(context, R.drawable.sprite_w1_pillar_selected),
                            anchorX = 0.4971f,
                            anchorY = 0.1225f,
                            diamondRxFrac = 0.4618f
                        ),
                        locked = MapSpriteSpec(
                            image = decodeBitmap(context, R.drawable.sprite_w1_pillar_locked),
                            anchorX = 0.4970f,
                            anchorY = 0.1245f,
                            diamondRxFrac = 0.4675f
                        ),
                        ruinCracked = MapSpriteSpec(
                            image = decodeBitmap(context, R.drawable.sprite_w1_ruin_cracked),
                            anchorX = 0.5000f,
                            anchorY = 0.1300f,
                            diamondRxFrac = 0.4700f
                        ),
                        ruinBroken = MapSpriteSpec(
                            image = decodeBitmap(context, R.drawable.sprite_w1_ruin_broken),
                            anchorX = 0.5000f,
                            anchorY = 0.2200f,
                            diamondRxFrac = 0.4400f
                        ),
                        ruinCrumbled = MapSpriteSpec(
                            image = decodeBitmap(context, R.drawable.sprite_w1_ruin_crumbled),
                            anchorX = 0.5000f,
                            anchorY = 0.1450f,
                            diamondRxFrac = 0.4550f
                        ),
                        stairSegment = decodeBitmap(context, R.drawable.sprite_w1_stair_segment),
                        verticalLadder = decodeBitmap(context, R.drawable.sprite_w1_ladder_vertical)
                    )
                }
                world1Assets!!
            }
        }
    }

    internal suspend fun getWorld2Assets(context: Context): World2MapAssets {
        world2Assets?.let { return it }
        return withContext(Dispatchers.IO) {
            decodeMutex.withLock {
                world2Assets ?: World2MapAssets(
                    bgPortalRing = decodeBitmap(context, R.drawable.sprite_w2_bg_portal_ring),
                    bgPortalPad = decodeBitmap(context, R.drawable.sprite_w2_bg_portal_pad),
                    bgArchMonolith = decodeBitmap(context, R.drawable.sprite_w2_bg_arch_monolith),
                    bgSpireMonolith = decodeBitmap(context, R.drawable.sprite_w2_bg_spire_monolith),
                    unlocked = MapSpriteSpec(
                        image = decodeBitmap(context, R.drawable.sprite_w2_shard_unlocked),
                        anchorX = 0.5150f,
                        anchorY = 0.4550f,
                        diamondRxFrac = 0.4400f
                    ),
                    completed = MapSpriteSpec(
                        image = decodeBitmap(context, R.drawable.sprite_w2_shard_completed),
                        anchorX = 0.4978f,
                        anchorY = 0.1853f,
                        diamondRxFrac = 0.4578f
                    ),
                    selected = MapSpriteSpec(
                        image = decodeBitmap(context, R.drawable.sprite_w2_shard_selected),
                        anchorX = 0.4978f,
                        anchorY = 0.2255f,
                        diamondRxFrac = 0.4581f
                    ),
                    locked = MapSpriteSpec(
                        image = decodeBitmap(context, R.drawable.sprite_w2_shard_locked),
                        anchorX = 0.4891f,
                        anchorY = 0.2400f,
                        diamondRxFrac = 0.4638f
                    )
                ).also { world2Assets = it }
            }
        }
    }

    internal fun peekSharedCrests(): SharedCrestSprites? = sharedCrests
    internal fun peekWorld1Assets(): World1MapAssets? = world1Assets
    internal fun peekWorld2Assets(): World2MapAssets? = world2Assets

    internal suspend fun prewarmWorld1(context: Context) {
        val appContext = context.applicationContext
        getSharedCrests(appContext)
        getWorld1Assets(appContext)
    }
}
