package com.quickshop.ecommerce.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.quickshop.ecommerce.R;
import com.quickshop.ecommerce.models.Review;

import java.util.List;
import java.util.Locale;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private final Context context;
    private List<Review> reviews;

    public ReviewAdapter(Context context, List<Review> reviews) {
        this.context = context;
        this.reviews = reviews;
    }

    public void updateReviews(List<Review> newReviews) {
        this.reviews = newReviews;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_review, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Review review = reviews.get(position);
        holder.txtReviewAuthor.setText(review.getUserName());
        holder.txtReviewDate.setText(review.getDate());
        holder.txtReviewRatingScore.setText(String.format(Locale.US, "%.1f", review.getRating()));
        holder.txtReviewComment.setText(review.getComment());
    }

    @Override
    public int getItemCount() {
        return reviews.size();
    }

    static class ReviewViewHolder extends RecyclerView.ViewHolder {
        TextView txtReviewAuthor;
        TextView txtReviewDate;
        TextView txtReviewRatingScore;
        TextView txtReviewComment;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            txtReviewAuthor = itemView.findViewById(R.id.txtReviewAuthor);
            txtReviewDate = itemView.findViewById(R.id.txtReviewDate);
            txtReviewRatingScore = itemView.findViewById(R.id.txtReviewRatingScore);
            txtReviewComment = itemView.findViewById(R.id.txtReviewComment);
        }
    }
}
