package de.nodrinkbuddy.app.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import de.nodrinkbuddy.app.R;

public final class UiKit {
    private UiKit() {}

    public static int dp(Context ctx, int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics()
        ));
    }

    public static int color(Context ctx, int colorRes) {
        return ctx.getColor(colorRes);
    }

    public static Drawable roundedBox(Context ctx, int fillColor, int strokeColor, int strokeDp, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.RECTANGLE);
        gd.setCornerRadius(dp(ctx, radiusDp));
        gd.setColor(fillColor);
        if (strokeDp > 0) {
            gd.setStroke(dp(ctx, strokeDp), strokeColor);
        }
        return gd;
    }

    public static Drawable rippleRounded(Context ctx, int fillColor, int strokeColor, int strokeDp, int radiusDp) {
        Drawable content = roundedBox(ctx, fillColor, strokeColor, strokeDp, radiusDp);
        int rippleColor = Color.argb(46, 0, 0, 0);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, null);
    }

    public static Drawable circle(Context ctx, int fillColor, int strokeColor, int strokeDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(fillColor);
        if (strokeDp > 0) {
            gd.setStroke(dp(ctx, strokeDp), strokeColor);
        }
        return gd;
    }

    public static LinearLayout card(Context ctx) {
        return card(ctx, color(ctx, R.color.ndb_surface), color(ctx, R.color.ndb_outline), 20);
    }

    public static LinearLayout card(Context ctx, int fillColor, int strokeColor, int radiusDp) {
        LinearLayout ll = new LinearLayout(ctx);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setBackground(roundedBox(ctx, fillColor, strokeColor, 1, radiusDp));
        int p = dp(ctx, 18);
        ll.setPadding(p, p, p, p);
        return ll;
    }

    public static TextView label(Context ctx, String text, float sp, int colorVal, boolean bold) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(colorVal);
        if (bold) {
            tv.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return tv;
    }

    public static TextView pillButton(
            Context ctx,
            String text,
            int bgColor,
            int textColor,
            int strokeColor,
            int strokeDp,
            int radiusDp,
            int heightDp,
            View.OnClickListener onClick
    ) {
        TextView btn = new TextView(ctx);
        btn.setText(text);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(textColor);
        btn.setGravity(Gravity.CENTER);
        btn.setSingleLine(false);
        btn.setMaxLines(2);
        btn.setMinHeight(dp(ctx, heightDp));
        btn.setPadding(dp(ctx, 12), dp(ctx, 10), dp(ctx, 12), dp(ctx, 10));
        btn.setBackground(rippleRounded(ctx, bgColor, strokeColor, strokeDp, radiusDp));
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setOnClickListener(onClick);
        return btn;
    }

    public static View spacer(Context ctx, int heightDp) {
        View v = new View(ctx);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, heightDp)
        ));
        return v;
    }

    public static View hSpacer(Context ctx, int widthDp) {
        View v = new View(ctx);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                dp(ctx, widthDp), 1
        ));
        return v;
    }

    public static View divider(Context ctx) {
        View v = new View(ctx);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(ctx, 1)
        );
        lp.topMargin = dp(ctx, 10);
        lp.bottomMargin = dp(ctx, 10);
        v.setLayoutParams(lp);
        v.setBackgroundColor(color(ctx, R.color.ndb_outline));
        return v;
    }
}
