package com.example.thesissense.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.thesissense.R
import com.example.thesissense.model.DefenseMessage
import com.example.thesissense.model.MessageType

class DefenseConversationAdapter(
    private val messages: MutableList<DefenseMessage>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_QUESTION = 0
        private const val VIEW_TYPE_USER_ANSWER = 1
        private const val VIEW_TYPE_AI_FEEDBACK = 2
    }

    override fun getItemViewType(position: Int): Int {
        return when (messages[position].type) {
            MessageType.QUESTION -> VIEW_TYPE_QUESTION
            MessageType.USER_ANSWER -> VIEW_TYPE_USER_ANSWER
            MessageType.AI_FEEDBACK -> VIEW_TYPE_AI_FEEDBACK
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_QUESTION -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_defense_question, parent, false)
                QuestionViewHolder(view)
            }
            VIEW_TYPE_USER_ANSWER -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_defense_answer, parent, false)
                AnswerViewHolder(view)
            }
            else -> {
                val view = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_defense_feedback, parent, false)
                FeedbackViewHolder(view)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = messages[position]
        when (holder) {
            is QuestionViewHolder -> holder.bind(message)
            is AnswerViewHolder -> holder.bind(message)
            is FeedbackViewHolder -> holder.bind(message)
        }
    }

    override fun getItemCount() = messages.size

    fun addMessage(message: DefenseMessage) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }

    class QuestionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvQuestion: TextView = itemView.findViewById(R.id.tvQuestionContent)

        fun bind(message: DefenseMessage) {
            tvQuestion.text = message.content
        }
    }

    class AnswerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvAnswer: TextView = itemView.findViewById(R.id.tvAnswerContent)

        fun bind(message: DefenseMessage) {
            tvAnswer.text = message.content
        }
    }

    class FeedbackViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvScore: TextView = itemView.findViewById(R.id.tvScore)
        private val tvFeedback: TextView = itemView.findViewById(R.id.tvFeedback)
        private val tvStrengths: TextView = itemView.findViewById(R.id.tvStrengths)
        private val tvImprovements: TextView = itemView.findViewById(R.id.tvImprovements)

        fun bind(message: DefenseMessage) {
            message.rating?.let { rating ->
                tvScore.text = "${rating.score}/10"
                tvFeedback.text = rating.feedback
                tvStrengths.text = "✓ ${rating.strengths}"
                tvImprovements.text = "⚠ ${rating.improvements}"
            }
        }
    }
}
