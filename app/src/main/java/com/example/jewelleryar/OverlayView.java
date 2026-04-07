package com.example.jewelleryar;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

public class OverlayView extends View {

    private float leftX = -1, leftY = -1;
    private float rightX = -1, rightY = -1;
    private float neckX = -1, neckY = -1;
    private float faceWidth = 200;

    private Paint paint;
    private Paint doriPaint;
    private Bitmap selectedBitmap;
    private String selectedCategory = "earring";
    private boolean selectedIsPair = false;

    private static final int WHITE_THRESHOLD = 220;

    public OverlayView(Context context, AttributeSet attrs) {
        super(context, attrs);

        paint = new Paint();
        paint.setAntiAlias(true);
        paint.setFilterBitmap(true);
        paint.setDither(true);

        doriPaint = new Paint();
        doriPaint.setColor(0xFFB8860B);
        doriPaint.setStrokeWidth(4f);
        doriPaint.setStyle(Paint.Style.STROKE);
        doriPaint.setAntiAlias(true);
        doriPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    private Bitmap removeWhiteBackground(Bitmap src) {
        int width = src.getWidth();
        int height = src.getHeight();
        Bitmap result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        int[] pixels = new int[width * height];
        src.getPixels(pixels, 0, width, 0, 0, width, height);

        for (int i = 0; i < pixels.length; i++) {
            int pixel = pixels[i];
            int r = Color.red(pixel);
            int g = Color.green(pixel);
            int b = Color.blue(pixel);

            if (r > WHITE_THRESHOLD && g > WHITE_THRESHOLD && b > WHITE_THRESHOLD) {
                pixels[i] = Color.TRANSPARENT;
            } else {
                // Smooth transparency for near-white edges
                int brightness = (r + g + b) / 3;
                if (brightness > 180) { // Lower threshold for edge softening
                    int alpha = (int) ((255 - brightness) * 2.5); // Steep falloff
                    alpha = Math.max(0, Math.min(255, alpha));
                    pixels[i] = Color.argb(alpha, r, g, b);
                }
            }
        }

        result.setPixels(pixels, 0, width, 0, 0, width, height);
        return result;
    }

    /**
     * Splits a pair earring image: returns left half for left ear.
     */
    private Bitmap getLeftEarring(Bitmap pairBitmap) {
        int halfWidth = pairBitmap.getWidth() / 2;
        return Bitmap.createBitmap(pairBitmap, 0, 0, halfWidth, pairBitmap.getHeight());
    }

    /**
     * Splits a pair earring image: returns right half (mirrored) for right ear.
     */
    private Bitmap getRightEarring(Bitmap pairBitmap) {
        int halfWidth = pairBitmap.getWidth() / 2;
        Bitmap rightHalf = Bitmap.createBitmap(pairBitmap, halfWidth, 0, halfWidth, pairBitmap.getHeight());
        // Mirror horizontally for correct orientation
        Matrix matrix = new Matrix();
        matrix.preScale(-1, 1);
        return Bitmap.createBitmap(rightHalf, 0, 0, rightHalf.getWidth(), rightHalf.getHeight(), matrix, true);
    }

    public void setSelectedJewellery(int drawableResId, String category, boolean isPair) {
        this.selectedCategory = category;
        this.selectedIsPair = isPair;
        if (drawableResId != -1) {
            Bitmap raw = BitmapFactory.decodeResource(getResources(), drawableResId);
            if (raw != null) {
                selectedBitmap = removeWhiteBackground(raw);
            }
        } else {
            selectedBitmap = null;
        }
        invalidate();
    }

    public void updateCoordinates(float lx, float ly, float rx, float ry, float nx, float ny, float faceW) {
        leftX = lx;
        leftY = ly;
        rightX = rx;
        rightY = ry;
        neckX = nx;
        neckY = ny;
        faceWidth = faceW;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (selectedBitmap == null) return;

        float bitmapRatio = (float) selectedBitmap.getWidth() / selectedBitmap.getHeight();

        if ("earring".equalsIgnoreCase(selectedCategory) && leftX != -1 && rightX != -1) {
            int earringWidth = (int) (faceWidth * 0.38f);
            int earringHeight = (int) (earringWidth / (selectedIsPair ? (bitmapRatio / 2f) : bitmapRatio));
            int earDropOffset = (int)(earringWidth * 0.1f);

            if (selectedIsPair) { 
                Bitmap leftEarring = getLeftEarring(selectedBitmap);
                Bitmap rightEarring = getRightEarring(selectedBitmap);

                Bitmap scaledLeft = Bitmap.createScaledBitmap(leftEarring, earringWidth, earringHeight, true);
                Bitmap scaledRight = Bitmap.createScaledBitmap(rightEarring, earringWidth, earringHeight, true);

                canvas.drawBitmap(scaledLeft, leftX - earringWidth / 2f, leftY + earDropOffset, paint);
                // Draw right half (already mirrored in getRightEarring)
                canvas.drawBitmap(scaledRight, rightX - earringWidth / 2f, rightY + earDropOffset, paint);
            } else {
                Bitmap scaledEarring = Bitmap.createScaledBitmap(selectedBitmap, earringWidth, earringHeight, true);
                canvas.drawBitmap(scaledEarring, leftX - earringWidth / 2f, leftY + earDropOffset, paint);
                canvas.drawBitmap(mirroredBitmap(scaledEarring), rightX - earringWidth / 2f, rightY + earDropOffset, paint);
            }

        } else if ("necklace".equalsIgnoreCase(selectedCategory) && neckX != -1) {
            int necklaceWidth = (int) (faceWidth * 1.3f);
            int necklaceHeight = (int) (necklaceWidth / bitmapRatio);

            Bitmap scaledNecklace = Bitmap.createScaledBitmap(selectedBitmap, necklaceWidth, necklaceHeight, true);
            canvas.drawBitmap(scaledNecklace,
                    neckX - necklaceWidth / 2f,
                    neckY - necklaceHeight / 3f,
                    paint);

        } else if ("short_necklace".equalsIgnoreCase(selectedCategory) && neckX != -1) {
            int pendantWidth = (int) (faceWidth * 0.4f);
            int pendantHeight = (int) (pendantWidth / bitmapRatio);
            doriPaint.setStrokeWidth(Math.max(3f, faceWidth * 0.012f));

            if (leftX != -1 && rightX != -1) {
                Path doriLeft = new Path();
                doriLeft.moveTo(leftX, leftY);
                doriLeft.quadTo((leftX + neckX) / 2, neckY - pendantHeight * 0.2f, neckX, neckY);
                canvas.drawPath(doriLeft, doriPaint);

                Path doriRight = new Path();
                doriRight.moveTo(rightX, rightY);
                doriRight.quadTo((rightX + neckX) / 2, neckY - pendantHeight * 0.2f, neckX, neckY);
                canvas.drawPath(doriRight, doriPaint);
            }

            Bitmap scaledPendant = Bitmap.createScaledBitmap(selectedBitmap, pendantWidth, pendantHeight, true);
            canvas.drawBitmap(scaledPendant,
                    neckX - pendantWidth / 2f,
                    neckY - pendantHeight / 5f,
                    paint);

        } else if ("long_necklace".equalsIgnoreCase(selectedCategory) && neckX != -1) {
            int pendantWidth = (int) (faceWidth * 0.45f);
            int pendantHeight = (int) (pendantWidth / bitmapRatio);
            doriPaint.setStrokeWidth(Math.max(3f, faceWidth * 0.012f));

            float dropY = neckY + faceWidth * 0.55f;

            if (leftX != -1 && rightX != -1) {
                Path doriLeft = new Path();
                doriLeft.moveTo(leftX, leftY);
                doriLeft.quadTo((leftX + neckX) / 2, dropY - pendantHeight * 0.3f, neckX, dropY);
                canvas.drawPath(doriLeft, doriPaint);

                Path doriRight = new Path();
                doriRight.moveTo(rightX, rightY);
                doriRight.quadTo((rightX + neckX) / 2, dropY - pendantHeight * 0.3f, neckX, dropY);
                canvas.drawPath(doriRight, doriPaint);
            }

            Bitmap scaledPendant = Bitmap.createScaledBitmap(selectedBitmap, pendantWidth, pendantHeight, true);
            canvas.drawBitmap(scaledPendant,
                    neckX - pendantWidth / 2f,
                    dropY - pendantHeight / 5f,
                    paint);
        }
    }

    private Bitmap mirroredBitmap(Bitmap src) {
        Matrix mirror = new Matrix();
        mirror.preScale(-1, 1);
        return Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), mirror, true);
    }
}