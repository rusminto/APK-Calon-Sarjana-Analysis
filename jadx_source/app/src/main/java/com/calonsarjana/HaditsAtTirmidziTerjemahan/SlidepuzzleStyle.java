package com.calonsarjana.HaditsAtTirmidziTerjemahan;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public final class SlidepuzzleStyle {
    public static final int ACCENT = -429290;
    public static final int BG = -15069176;
    public static final int DIALOG_BG = -14937072;
    public static final int GOLD_STAR = -429290;
    public static final int PRIMARY = -8639214;
    public static final int SECONDARY = -14937072;
    public static final int TEXT = -2067;
    public static final int TEXT_DIM = -4046580;

    public static int dp(Context context, int i) {
        return Math.round(i * context.getResources().getDisplayMetrics().density);
    }

    public static int alphaF(int i, float f) {
        return Color.argb((int) (f * 255.0f), Color.red(i), Color.green(i), Color.blue(i));
    }

    public static int whiteF(float f) {
        return Color.argb((int) (f * 255.0f), 255, 255, 255);
    }

    public static GradientDrawable rounded(Context context, int i, float f) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(context, (int) f));
        return gradientDrawable;
    }

    public static GradientDrawable rounded(Context context, int i, float f, int i2, float f2) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(context, (int) f));
        int i3 = (int) f2;
        if (i3 > 0 || i2 != 0) {
            gradientDrawable.setStroke(dp(context, Math.max(1, i3)), i2);
        }
        return gradientDrawable;
    }

    public static GradientDrawable roundedFill(Context context, int i, float f) {
        return rounded(context, i, f);
    }

    public static GradientDrawable pill(Context context, int i) {
        return rounded(context, i, 100.0f);
    }

    public static GradientDrawable roundedFillStroke(Context context, int i, float f, int i2, float f2) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(context, (int) f));
        gradientDrawable.setStroke(dp(context, (int) f2), i2);
        return gradientDrawable;
    }

    public static GradientDrawable verticalGradient(Context context, int i, int i2, float f) {
        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{i, i2});
        gradientDrawable.setCornerRadius(dp(context, (int) f));
        return gradientDrawable;
    }

    public static View vSpacer(Context context, int i) {
        View view = new View(context);
        view.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(context, i)));
        return view;
    }

    public static View hGap(Context context, int i) {
        View view = new View(context);
        view.setLayoutParams(new LinearLayout.LayoutParams(dp(context, i), 1));
        return view;
    }

    public static TextView text(Context context, String str, float f, int i, int i2) {
        TextView textView = new TextView(context);
        textView.setText(str);
        textView.setTextColor(i);
        textView.setTextSize(2, f);
        textView.setTypeface(Typeface.SERIF, i2);
        return textView;
    }

    public static TextView textBold(Context context, String str, float f, int i) {
        return text(context, str, f, i, 1);
    }

    public static GradientDrawable miniSquareBg(Context context, boolean z) {
        return rounded(context, z ? 872415231 : 436207615, 4.0f);
    }

    public static GradientDrawable tileGradient(Context context, float f) {
        return verticalGradient(context, -429290, PRIMARY, f);
    }

    public static GradientDrawable winGradient(Context context, float f) {
        return verticalGradient(context, -14498466, -15445203, f);
    }
}
