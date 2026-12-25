package com.example.assignmnet_two;

import android.widget.ImageView;

/** A mole and the image that represents its position on the board. */
public class Mole {
    private final int index;
    private final ImageView imageView;
    private boolean isVisible;

    public Mole(int index, ImageView imageView) {
        this.index = index;
        this.imageView = imageView;
        setVisible(false);
    }

    public int getIndex() {
        return index;
    }

    public ImageView getImageView() {
        return imageView;
    }

    public boolean isVisible() {
        return isVisible;
    }

    public void setVisible(boolean visible) {
        isVisible = visible;
        // Keep the hole on screen even when the mole is hidden.
        imageView.setImageResource(visible ? R.drawable.img_with_mole : R.drawable.img_without_mole);
        int description = visible ? R.string.visible_mole : R.string.empty_hole;
        imageView.setContentDescription(imageView.getContext().getString(description, index + 1));
    }
}
