package com.studyminder.ui.rank

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.studyminder.R
import com.studyminder.adapter.RankBadgeAdapter
import com.studyminder.data.model.Rank
import com.studyminder.data.repository.StudyRepository
import com.studyminder.databinding.FragmentRankBinding

class RankFragment : Fragment() {

    private var _binding: FragmentRankBinding? = null
    private val binding get() = _binding!!
    private lateinit var repo: StudyRepository
    private lateinit var adapter: RankBadgeAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRankBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repo = StudyRepository.getInstance(requireContext())

        adapter = RankBadgeAdapter()
        binding.rvRanks.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@RankFragment.adapter
            isNestedScrollingEnabled = false
        }

        loadData()
    }

    private fun loadData() {
        val totalPoints = repo.getTotalMarkAsDone()
        val currentRank = Rank.forPoints(totalPoints)
        val nextRank = Rank.nextForPoints(totalPoints)

        if (currentRank == null) {
            // Below Acolyte: show "Seeker" placeholder progressing toward the first rank.
            binding.ivCurrentBadge.setImageResource(R.drawable.ic_seeker_badge)
            binding.tvCurrentRankName.text = getString(R.string.unranked_title)
            binding.tvCurrentRankQuote.text = getString(R.string.unranked_quote)

            val target = Rank.ACOLYTE.threshold
            binding.tvRankProgressLabel.text = "$totalPoints / $target Mark As Done"
            binding.progressRank.max = target
            binding.progressRank.progress = totalPoints
        } else {
            binding.ivCurrentBadge.setImageResource(currentRank.drawableRes)
            binding.tvCurrentRankName.text = "${currentRank.tier}  ${currentRank.title}"
            binding.tvCurrentRankQuote.text = currentRank.quote

            val pointsInRank = totalPoints - currentRank.threshold
            if (nextRank != null) {
                val target = nextRank.threshold - currentRank.threshold
                binding.tvRankProgressLabel.text = "$pointsInRank / $target Mark As Done"
                binding.progressRank.max = target
                binding.progressRank.progress = pointsInRank
            } else {
                // Max rank reached
                binding.tvRankProgressLabel.text = getString(R.string.max_rank_label)
                binding.progressRank.max = 1
                binding.progressRank.progress = 1
            }
        }

        adapter.submitTotalPoints(totalPoints)
    }

    override fun onResume() {
        super.onResume()
        loadData()
        // Mark the current rank as "seen" so it won't re-trigger a rank-up notification.
        repo.acknowledgeCurrentRank()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
