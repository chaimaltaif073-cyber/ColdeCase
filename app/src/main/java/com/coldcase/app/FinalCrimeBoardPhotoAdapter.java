package com.coldcase.app;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FinalCrimeBoardPhotoAdapter
        extends RecyclerView.Adapter<FinalCrimeBoardPhotoAdapter.PhotoViewHolder> {

    private final List<BoardPhoto> photos = new ArrayList<>();

    public void setPhotos(List<BoardPhoto> newPhotos) {
        photos.clear();
        if (newPhotos != null) {
            photos.addAll(newPhotos);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PhotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cork_photo, parent, false);
        return new PhotoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PhotoViewHolder holder, int position) {
        BoardPhoto photo = photos.get(position);

        holder.caption.setText(
                photo.getCaption() == null || photo.getCaption().isEmpty()
                        ? "Evidence Item #" + (position + 1)
                        : photo.getCaption()
        );

        String date = new SimpleDateFormat(
                "dd MMM yyyy",
                Locale.getDefault()
        ).format(new Date(photo.getCreatedAt()));

        holder.date.setText("LOGGED: " + date);

        String path = photo.getImageUri();
        if (path != null && new File(path).exists()) {
            holder.image.setImageURI(Uri.fromFile(new File(path)));
        } else {
            holder.image.setImageDrawable(null);
        }
    }

    @Override
    public int getItemCount() {
        return photos.size();
    }

    static class PhotoViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView caption;
        TextView date;

        PhotoViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.finalPhotoImage);
            caption = itemView.findViewById(R.id.finalPhotoCaption);
            date = itemView.findViewById(R.id.finalPhotoDate);
        }
    }
}
