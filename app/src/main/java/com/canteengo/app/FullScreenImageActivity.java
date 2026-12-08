
package com.canteengo.app;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;

import com.bumptech.glide.Glide;
import com.github.chrisbanes.photoview.PhotoView;

public class FullScreenImageActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String imageSource = getIntent().getStringExtra("imageSource");

        if (imageSource == null || imageSource.trim().isEmpty()) {
            finish();
            return;
        }

        getWindow().setStatusBarColor(
                android.graphics.Color.BLACK
        );

        getWindow().setNavigationBarColor(
                android.graphics.Color.BLACK
        );

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(android.graphics.Color.BLACK);

        PhotoView photoView = new PhotoView(this);

        photoView.setLayoutParams(
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                )
        );

        photoView.setScaleType(
                android.widget.ImageView.ScaleType.FIT_CENTER
        );

        Glide.with(this)
                .load(imageSource)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(photoView);

        ImageButton closeButton = new ImageButton(this);

        closeButton.setImageResource(
                android.R.drawable.ic_menu_close_clear_cancel
        );

        closeButton.setBackgroundColor(
                android.graphics.Color.TRANSPARENT
        );

        FrameLayout.LayoutParams closeParams =
                new FrameLayout.LayoutParams(
                        52,
                        52,
                        Gravity.TOP | Gravity.END
                );

        closeParams.setMargins(0, 16, 16, 0);

        closeButton.setLayoutParams(closeParams);

        closeButton.setOnClickListener(v -> finish());

        root.addView(photoView);
        root.addView(closeButton);

        setContentView(root);
    }
}
