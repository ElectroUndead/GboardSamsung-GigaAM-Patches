package dev.jason.gboardpatches.extension.settings;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/**
 * Unified Samsung One UI 8-style switch drawables used across all GboardSamsung settings screens.
 *
 * <p>Proportions match One UI 8 precisely: 36x20dp slim pill track with a 16dp circular white
 * thumb. {@code THUMB_BOX_DP} is kept at 18dp so Android's {@code Switch.onMeasure()}
 * ({@code max(mSwitchMinWidth, 2 * mThumbWidth)}) never stretches the track past 36dp.
 */
public final class GboardPatchesSwitchDrawables {
    public static final int TRACK_WIDTH_DP = 34;
    public static final int TRACK_HEIGHT_DP = 20;
    public static final int THUMB_BOX_DP = 17;
    public static final int HORIZONTAL_PADDING_DP = 0;
    private static final long ANIMATION_DURATION_MS = 160L;

    private GboardPatchesSwitchDrawables() {
    }

    public static final class Colors {
        public final int checkedTrack;
        public final int uncheckedTrack;
        public final int uncheckedOutline;
        public final int checkedThumb;
        public final int uncheckedThumb;
        public final int checkMark;

        public Colors(int checkedTrack, int uncheckedTrack, int uncheckedOutline,
                int checkedThumb, int uncheckedThumb, int checkMark) {
            this.checkedTrack = checkedTrack;
            this.uncheckedTrack = uncheckedTrack;
            this.uncheckedOutline = uncheckedOutline;
            this.checkedThumb = checkedThumb;
            this.uncheckedThumb = uncheckedThumb;
            this.checkMark = checkMark;
        }
    }

    abstract static class AnimatedStateDrawable extends Drawable {
        final float density;
        final Colors colors;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float checkedProgress;
        float pressedProgress;
        private boolean checked;
        private boolean pressed;
        private ValueAnimator checkedAnimator;
        private ValueAnimator pressedAnimator;

        AnimatedStateDrawable(float density, Colors colors) {
            this.density = density;
            this.colors = colors;
        }

        @Override
        public boolean isStateful() {
            return true;
        }

        @Override
        protected boolean onStateChange(int[] state) {
            boolean nextChecked = false;
            boolean nextPressed = false;
            boolean enabled = false;
            if (state != null) {
                for (int value : state) {
                    if (value == android.R.attr.state_checked) {
                        nextChecked = true;
                    } else if (value == android.R.attr.state_pressed) {
                        nextPressed = true;
                    } else if (value == android.R.attr.state_enabled) {
                        enabled = true;
                    }
                }
            }
            nextPressed = nextPressed && enabled;
            boolean changed = false;
            if (nextChecked != checked) {
                checked = nextChecked;
                checkedAnimator = animate(checkedAnimator, checkedProgress, checked ? 1f : 0f,
                        true);
                changed = true;
            }
            if (nextPressed != pressed) {
                pressed = nextPressed;
                pressedAnimator = animate(pressedAnimator, pressedProgress, pressed ? 1f : 0f,
                        false);
                changed = true;
            }
            return changed;
        }

        private ValueAnimator animate(ValueAnimator running, float from, float to,
                boolean checkedChannel) {
            if (running != null) {
                running.cancel();
            }
            if (!canAnimate()) {
                setProgress(checkedChannel, to);
                return null;
            }
            ValueAnimator animator = ValueAnimator.ofFloat(from, to);
            animator.setDuration(ANIMATION_DURATION_MS);
            animator.setInterpolator(new DecelerateInterpolator());
            animator.addUpdateListener(animation ->
                    setProgress(checkedChannel, (float) animation.getAnimatedValue()));
            animator.start();
            return animator;
        }

        private void setProgress(boolean checkedChannel, float value) {
            if (checkedChannel) {
                checkedProgress = value;
            } else {
                pressedProgress = value;
            }
            invalidateSelf();
        }

        private boolean canAnimate() {
            Callback callback = getCallback();
            return callback instanceof View && ((View) callback).isAttachedToWindow();
        }

        int px(float valueDp) {
            return Math.round(valueDp * density);
        }

        @Override
        public boolean getPadding(Rect padding) {
            int horizontal = px(HORIZONTAL_PADDING_DP);
            padding.set(horizontal, 0, horizontal, 0);
            return true;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    public static final class TrackDrawable extends AnimatedStateDrawable {
        private final RectF rect = new RectF();

        public TrackDrawable(float density, Colors colors) {
            super(density, colors);
        }

        @Override
        public int getIntrinsicWidth() {
            return px(TRACK_WIDTH_DP);
        }

        @Override
        public int getIntrinsicHeight() {
            return px(TRACK_HEIGHT_DP);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty()) {
                return;
            }
            float height = Math.min(bounds.height(), px(TRACK_HEIGHT_DP));
            float top = bounds.centerY() - (height / 2f);
            rect.set(bounds.left, top, bounds.right, top + height);
            float radius = height / 2f;

            int offTrack = resolveOffTrackColor(colors.uncheckedTrack);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(blend(offTrack, colors.checkedTrack, checkedProgress));
            canvas.drawRoundRect(rect, radius, radius, paint);
        }

        private static int resolveOffTrackColor(int base) {
            float lum = (0.299f * Color.red(base) + 0.587f * Color.green(base)
                    + 0.114f * Color.blue(base)) / 255f;
            if (lum > 0.55f) {
                return Color.parseColor("#9A999E");
            }
            return Color.parseColor("#545963");
        }
    }

    public static final class ThumbDrawable extends AnimatedStateDrawable {
        public ThumbDrawable(float density, Colors colors) {
            super(density, colors);
        }

        @Override
        public int getIntrinsicWidth() {
            return px(THUMB_BOX_DP);
        }

        @Override
        public int getIntrinsicHeight() {
            return px(THUMB_BOX_DP);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty()) {
                return;
            }
            float centerX = bounds.exactCenterX();
            float centerY = bounds.exactCenterY();
            // Crisp One UI 8 circular thumb: 16dp diameter resting inside 20dp track, 17.6dp pressed.
            float radiusDp = 7.75f + (0.75f * pressedProgress);
            float radius = radiusDp * density;

            // Soft shadow halo.
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.argb(Math.round(28 + 10 * checkedProgress), 0, 0, 0));
            canvas.drawCircle(centerX, centerY + (0.65f * density), radius + (0.35f * density), paint);

            // Pure white circular thumb without checkmark.
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.WHITE);
            canvas.drawCircle(centerX, centerY, radius, paint);

            // Subtle hairline border.
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, 0.65f * density));
            paint.setColor(blend(Color.argb(46, 0, 0, 0), Color.argb(24, 0, 0, 0), checkedProgress));
            canvas.drawCircle(centerX, centerY, radius, paint);
        }
    }

    static int blend(int from, int to, float fraction) {
        float clamped = Math.max(0f, Math.min(1f, fraction));
        float inverse = 1f - clamped;
        return Color.argb(
                Math.round((Color.alpha(from) * inverse) + (Color.alpha(to) * clamped)),
                Math.round((Color.red(from) * inverse) + (Color.red(to) * clamped)),
                Math.round((Color.green(from) * inverse) + (Color.green(to) * clamped)),
                Math.round((Color.blue(from) * inverse) + (Color.blue(to) * clamped)));
    }
}
