package com.coldcase.app;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BoardPhotoAdapter extends ListAdapter<BoardPhoto, BoardPhotoAdapter.PhotoViewHolder> {

    public interface PhotoActions {
        void onDelete(BoardPhoto photo);
    }

    private final PhotoActions actions;

    public static final DiffUtil.ItemCallback<BoardPhoto> DIFF_CALLBACK = new DiffUtil.ItemCallback<BoardPhoto>() {
        @Override
        public boolean areItemsTheSame(@NonNull BoardPhoto oldItem, @NonNull BoardPhoto newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull BoardPhoto oldItem, @NonNull BoardPhoto newItem) {
            return oldItem.getCaption().equals(newItem.getCaption())
                    && oldItem.getImageUri().equals(newItem.getImageUri());
        }
    };

    public BoardPhotoAdapter(PhotoActions actions) {
        super(DIFF_CALLBACK);
        this.actions = actions;
    }

    public void setPhotos(List<BoardPhoto> newPhotos) {
        submitList(newPhotos);
    }

    @NonNull
    @Override
    public PhotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_board_photo, parent, false);

        return new PhotoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PhotoViewHolder holder, int position) {
        BoardPhoto photo = getItem(position);

        holder.caption.setText(
                photo.getCaption() == null || photo.getCaption().isEmpty()
                        ? "Untitled photo"
                        : photo.getCaption()
        );

        String date = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                .format(new Date(photo.getCreatedAt()));

        holder.date.setText("ADDED: " + date);

        String path = photo.getImageUri();
        if (path != null && new File(path).exists()) {
            holder.image.setImageURI(Uri.fromFile(new File(path)));
        } else {
            holder.image.setImageDrawable(null);
        }

        holder.deleteButton.setOnClickListener(v -> actions.onDelete(photo));
    }

    static class PhotoViewHolder extends RecyclerView.ViewHolder {

        ImageView image;
        TextView caption;
        TextView date;
        MaterialButton deleteButton;

        PhotoViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.boardPhotoImage);
            caption = itemView.findViewById(R.id.boardPhotoCaption);
            date = itemView.findViewById(R.id.boardPhotoDate);
            deleteButton = itemView.findViewById(R.id.deleteBoardPhotoButton);
        }
    }
}
