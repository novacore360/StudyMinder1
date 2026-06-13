package com.studyminder.adapter

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.RecyclerView
import com.studyminder.R
import com.studyminder.data.model.Rank
import com.studyminder.databinding.ItemRankLegendaryBinding
import com.studyminder.databinding.ItemRankNormalBinding

private const val TYPE_NORMAL = 0
private const val TYPE_LEGENDARY = 1

/**
 * Shows every rank in the StudyMinder Arcane Rank System.
 * Locked ranks are shown greyed-out with a lock icon; unlocked ranks show
 * in full color with a checkmark. The final five ranks (Sovereign ->
 * Finalform) use the oversized "legendary" item which lets the artwork
 * overflow above its card, with a glow + shine + slow float animation
 * once unlocked.
 */
class RankBadgeAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var totalPoints: Int = 0

    fun submitTotalPoints(points: Int) {
        totalPoints = points
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = Rank.entries.size

    override fun getItemViewType(position: Int): Int =
        if (Rank.entries[position].isLegendary) TYPE_LEGENDARY else TYPE_NORMAL

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_LEGENDARY) {
            LegendaryViewHolder(ItemRankLegendaryBinding.inflate(inflater, parent, false))
        } else {
            NormalViewHolder(ItemRankNormalBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val rank = Rank.entries[position]
        val unlocked = totalPoints >= rank.threshold
        when (holder) {
            is NormalViewHolder -> holder.bind(rank, unlocked)
            is LegendaryViewHolder -> holder.bind(rank, unlocked)
        }
    }

    override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
        super.onViewRecycled(holder)
        if (holder is LegendaryViewHolder) holder.cancelAnimations()
    }

    // --- Normal rank item ---
    class NormalViewHolder(private val b: ItemRankNormalBinding) : RecyclerView.ViewHolder(b.root) {
        private val grayscale = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })

        fun bind(rank: Rank, unlocked: Boolean) {
            val context = b.root.context
            b.ivBadge.setImageResource(rank.drawableRes)
            b.tvTitle.text = "${rank.tier}  ${rank.title}"
            b.tvQuote.text = rank.quote

            if (unlocked) {
                b.ivBadge.colorFilter = null
                b.ivBadge.alpha = 1f
                b.viewLockOverlay.visibility = View.GONE
                b.ivLockIcon.visibility = View.GONE
                b.ivCheck.visibility = View.VISIBLE
                b.tvThreshold.text = context.getString(R.string.rank_unlocked_format, rank.threshold)
            } else {
                b.ivBadge.colorFilter = grayscale
                b.ivBadge.alpha = 0.45f
                b.viewLockOverlay.visibility = View.VISIBLE
                b.ivLockIcon.visibility = View.VISIBLE
                b.ivCheck.visibility = View.GONE
                b.tvThreshold.text = context.getString(R.string.rank_locked_format, rank.threshold)
            }
        }
    }

    // --- Legendary rank item (Sovereign -> Finalform) ---
    class LegendaryViewHolder(private val b: ItemRankLegendaryBinding) : RecyclerView.ViewHolder(b.root) {
        private val grayscale = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })
        private val animators = mutableListOf<ValueAnimator>()

        fun bind(rank: Rank, unlocked: Boolean) {
            val context = b.root.context
            val density = context.resources.displayMetrics.density

            b.ivLegendaryBadge.setImageResource(rank.drawableRes)
            b.tvLegendaryTitle.text = "${rank.tier}  ${rank.title}"
            b.tvLegendaryQuote.text = rank.quote

            cancelAnimations()
            // Reset transient transforms in case the view was previously animated
            b.ivLegendaryBadge.translationY = 0f
            b.viewGlow.translationY = 0f

            if (unlocked) {
                b.ivLegendaryBadge.colorFilter = null
                b.ivLegendaryBadge.alpha = 1f
                b.viewLegendaryLockOverlay.visibility = View.GONE
                b.ivLegendaryLockIcon.visibility = View.GONE
                b.ivLegendaryStatus.setImageResource(R.drawable.ic_done)
                b.ivLegendaryStatus.imageTintList =
                    android.content.res.ColorStateList.valueOf(
                        context.getColor(R.color.mocha_green)
                    )
                b.tvLegendaryThreshold.text =
                    context.getString(R.string.rank_unlocked_format, rank.threshold)
                b.cardLegendary.setCardBackgroundColor(
                    ColorUtils.blendARGB(Color.WHITE, rank.glowColor, 0.10f)
                )

                // Glow aura
                b.viewGlow.alpha = 0.6f
                b.viewGlow.background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    gradientType = GradientDrawable.RADIAL_GRADIENT
                    gradientRadius = 70f * density
                    colors = intArrayOf(
                        ColorUtils.setAlphaComponent(rank.glowColor, 200),
                        ColorUtils.setAlphaComponent(rank.glowColorAccent, 60),
                        Color.TRANSPARENT
                    )
                }

                // Shine sweep
                b.viewShine.visibility = View.VISIBLE
                b.viewShine.background = GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(
                        Color.TRANSPARENT,
                        ColorUtils.setAlphaComponent(Color.WHITE, 160),
                        Color.TRANSPARENT
                    )
                )

                startAnimations(density)
            } else {
                b.ivLegendaryBadge.colorFilter = grayscale
                b.ivLegendaryBadge.alpha = 0.4f
                b.viewLegendaryLockOverlay.visibility = View.VISIBLE
                b.ivLegendaryLockIcon.visibility = View.VISIBLE
                b.ivLegendaryStatus.setImageResource(R.drawable.ic_lock)
                b.ivLegendaryStatus.imageTintList =
                    android.content.res.ColorStateList.valueOf(
                        context.getColor(R.color.text_hint)
                    )
                b.tvLegendaryThreshold.text =
                    context.getString(R.string.rank_locked_format, rank.threshold)
                b.cardLegendary.setCardBackgroundColor(context.getColor(R.color.rank_card_bg))

                b.viewGlow.background = null
                b.viewGlow.alpha = 0f
                b.viewShine.visibility = View.INVISIBLE
            }
        }

        private fun startAnimations(density: Float) {
            // Slow up/down float for the badge + its glow together
            val floatDistance = 6f * density
            listOf(b.ivLegendaryBadge, b.viewGlow).forEach { view ->
                val anim = ObjectAnimator.ofFloat(view, "translationY", 0f, -floatDistance, 0f).apply {
                    duration = 2600L
                    repeatCount = ValueAnimator.INFINITE
                    interpolator = android.view.animation.AccelerateDecelerateInterpolator()
                }
                anim.start()
                animators.add(anim)
            }

            // Glow pulse
            val glowAnim = ObjectAnimator.ofFloat(b.viewGlow, "alpha", 0.35f, 0.85f, 0.35f).apply {
                duration = 2200L
                repeatCount = ValueAnimator.INFINITE
                interpolator = android.view.animation.AccelerateDecelerateInterpolator()
            }
            glowAnim.start()
            animators.add(glowAnim)

            // Shine sweep across the badge
            val badgeWidth = b.ivLegendaryBadge.width.takeIf { it > 0 } ?: (120 * density).toInt()
            val travel = badgeWidth + (60f * density)
            b.viewShine.translationX = -travel
            val shineAnim = ObjectAnimator.ofFloat(b.viewShine, "translationX", -travel, travel).apply {
                duration = 2800L
                startDelay = 600L
                repeatCount = ValueAnimator.INFINITE
                repeatMode = ValueAnimator.RESTART
                interpolator = LinearInterpolator()
            }
            shineAnim.start()
            animators.add(shineAnim)
        }

        fun cancelAnimations() {
            animators.forEach { it.cancel() }
            animators.clear()
        }
    }
}
