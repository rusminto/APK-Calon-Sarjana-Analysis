package com.calonsarjana.HaditsAtTirmidziTerjemahan;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Property;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.timepicker.TimeModel;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends AppCompatActivity {
    private static final int CFG_COUNT = 4;
    private static final String[] CFG_NAMES = {"3×3", "4×4", "5×5", "6×6"};
    private static final int[] CFG_SIZES = {3, 4, 5, 6};
    private static final String K_LEVELS = "slide_levels";
    private static final String PREFS = "slide_prefs_java";
    private int activeCfgIdx;
    private int emptyIdx;
    private int moves;
    private Runnable pendingWinDialog;
    private boolean playOverlayVisible;
    private FrameLayout playShell;
    private FrameLayout root;
    private int seconds;
    private View[] tileCells;
    private int[] tiles;
    private TextView tvMovesChip;
    private TextView tvSecondsChip;
    private AlertDialog winDlg;
    private boolean won;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random rand = new Random();
    private final List<LevelData> levelDataList = new ArrayList();
    private final Runnable tickRunnable = new Runnable() { // from class: com.calonsarjana.HaditsAtTirmidziTerjemahan.MainActivity.1
        @Override // java.lang.Runnable
        public void run() {
            if (!MainActivity.this.playOverlayVisible || MainActivity.this.won) {
                return;
            }
            MainActivity.access$208(MainActivity.this);
            MainActivity.this.refreshPlayHeaderStats();
            MainActivity.this.handler.postDelayed(this, 1000L);
        }
    };

    static /* synthetic */ int access$208(MainActivity mainActivity) {
        int i = mainActivity.seconds;
        mainActivity.seconds = i + 1;
        return i;
    }

    private static final class LevelData {
        int bestMoves;
        int bestTime;
        final int idx;
        int stars;
        boolean unlocked;

        LevelData(int i, int i2, int i3, int i4, boolean z) {
            this.idx = i;
            this.stars = i2;
            this.bestMoves = i3;
            this.bestTime = i4;
            this.unlocked = z;
        }

        JSONObject toJson() throws Exception {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("level", this.idx);
            jSONObject.put("stars", this.stars);
            jSONObject.put("unlocked", this.unlocked);
            jSONObject.put("bestMoves", this.bestMoves);
            jSONObject.put("bestTime", this.bestTime);
            return jSONObject;
        }

        static LevelData fromJson(JSONObject jSONObject) throws Exception {
            return new LevelData(jSONObject.optInt("level", 0), jSONObject.optInt("stars", 0), jSONObject.optInt("bestMoves", 0), jSONObject.optInt("bestTime", 0), jSONObject.optBoolean("unlocked", false));
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        boolean z = true;
        setRequestedOrientation(1);
        FrameLayout frameLayout = new FrameLayout(this);
        this.root = frameLayout;
        frameLayout.setBackgroundColor(SlidepuzzleStyle.BG);
        setContentView(this.root);
        Window window = getWindow();
        if (window != null) {
            window.setStatusBarColor(SlidepuzzleStyle.BG);
            window.setNavigationBarColor(SlidepuzzleStyle.BG);
        }
        loadLevels();
        ensureLevelCount();
        ensureFirstLevelPlayable();
        showHome();
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(z) { // from class: com.calonsarjana.HaditsAtTirmidziTerjemahan.MainActivity.2
            @Override // androidx.activity.OnBackPressedCallback
            public void handleOnBackPressed() {
                if (MainActivity.this.playOverlayVisible) {
                    MainActivity.this.dismissPlayOverlay();
                } else {
                    MainActivity.this.finish();
                }
            }
        });
    }

    private void ensureLevelCount() {
        while (this.levelDataList.size() < 4) {
            List<LevelData> list = this.levelDataList;
            list.add(new LevelData(list.size(), 0, 0, 0, this.levelDataList.isEmpty()));
        }
    }

    private void ensureFirstLevelPlayable() {
        if (this.levelDataList.isEmpty() || this.levelDataList.get(0).unlocked) {
            return;
        }
        this.levelDataList.get(0).unlocked = true;
        saveLevels();
    }

    private void loadLevels() {
        this.levelDataList.clear();
        try {
            String string = getSharedPreferences(PREFS, 0).getString(K_LEVELS, null);
            if (string != null) {
                JSONArray jSONArray = new JSONArray(string);
                for (int i = 0; i < jSONArray.length(); i++) {
                    this.levelDataList.add(LevelData.fromJson(jSONArray.getJSONObject(i)));
                }
            }
        } catch (Exception unused) {
            this.levelDataList.clear();
        }
    }

    private void saveLevels() {
        try {
            JSONArray jSONArray = new JSONArray();
            Iterator<LevelData> it = this.levelDataList.iterator();
            while (it.hasNext()) {
                jSONArray.put(it.next().toJson());
            }
            getSharedPreferences(PREFS, 0).edit().putString(K_LEVELS, jSONArray.toString()).apply();
        } catch (Exception unused) {
        }
    }

    private int totalStars() {
        Iterator<LevelData> it = this.levelDataList.iterator();
        int i = 0;
        while (it.hasNext()) {
            i += it.next().stars;
        }
        return i;
    }

    private void fadeInView(View view, long j) {
        view.setAlpha(0.0f);
        view.animate().alpha(1.0f).setDuration(j).start();
    }

    private static final class LevelRowVH extends RecyclerView.ViewHolder {
        LevelRowVH(View view) {
            super(view);
        }
    }

    private void showHome() {
        this.handler.removeCallbacks(this.tickRunnable);
        cancelWinDialogRunnable();
        this.root.removeAllViews();
        int iDp = SlidepuzzleStyle.dp(this, 24);
        RelativeLayout relativeLayout = new RelativeLayout(this);
        relativeLayout.setBackgroundColor(SlidepuzzleStyle.BG);
        relativeLayout.setPadding(iDp, iDp, iDp, iDp);
        RelativeLayout relativeLayout2 = new RelativeLayout(this);
        relativeLayout2.setId(View.generateViewId());
        TextView textViewText = SlidepuzzleStyle.text(this, "🧩", 32.0f, -429290, 0);
        textViewText.setId(View.generateViewId());
        relativeLayout2.addView(textViewText, new RelativeLayout.LayoutParams(-2, -2));
        TextView textViewTextBold = SlidepuzzleStyle.textBold(this, "STAGE SELECT", 24.0f, SlidepuzzleStyle.TEXT);
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
        layoutParams.addRule(1, textViewText.getId());
        layoutParams.leftMargin = SlidepuzzleStyle.dp(this, 16);
        relativeLayout2.addView(textViewTextBold, layoutParams);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.addView(statChip("STARS: " + totalStars(), -429290));
        RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-2, -2);
        layoutParams2.addRule(11);
        relativeLayout2.addView(linearLayout, layoutParams2);
        RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(-1, -2);
        layoutParams3.topMargin = SlidepuzzleStyle.dp(this, 32);
        relativeLayout.addView(relativeLayout2, layoutParams3);
        RecyclerView recyclerView = new RecyclerView(this);
        recyclerView.setOverScrollMode(2);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(new RecyclerView.Adapter<LevelRowVH>() { // from class: com.calonsarjana.HaditsAtTirmidziTerjemahan.MainActivity.3
            @Override // androidx.recyclerview.widget.RecyclerView.Adapter
            public int getItemCount() {
                return 4;
            }

            @Override // androidx.recyclerview.widget.RecyclerView.Adapter
            public void onBindViewHolder(LevelRowVH levelRowVH, int i) {
            }

            @Override // androidx.recyclerview.widget.RecyclerView.Adapter
            public LevelRowVH onCreateViewHolder(ViewGroup viewGroup, int i) {
                MainActivity mainActivity = MainActivity.this;
                View viewMakeLevelCard = mainActivity.makeLevelCard(i, (LevelData) mainActivity.levelDataList.get(i));
                RecyclerView.LayoutParams layoutParams4 = new RecyclerView.LayoutParams(-1, -2);
                layoutParams4.bottomMargin = SlidepuzzleStyle.dp(MainActivity.this, 20);
                viewMakeLevelCard.setLayoutParams(layoutParams4);
                return new LevelRowVH(viewMakeLevelCard);
            }
        });
        RelativeLayout.LayoutParams layoutParams4 = new RelativeLayout.LayoutParams(-1, -1);
        layoutParams4.addRule(3, relativeLayout2.getId());
        layoutParams4.topMargin = SlidepuzzleStyle.dp(this, 24);
        relativeLayout.addView(recyclerView, layoutParams4);
        this.root.addView(relativeLayout, new FrameLayout.LayoutParams(-1, -1));
        relativeLayout.setScaleX(0.8f);
        relativeLayout.setScaleY(0.8f);
        relativeLayout.setAlpha(0.0f);
        relativeLayout.animate().scaleX(1.0f).scaleY(1.0f).alpha(1.0f).setDuration(400L).start();
    }

    private LinearLayout statChip(String str, int i) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setPadding(SlidepuzzleStyle.dp(this, 16), SlidepuzzleStyle.dp(this, 8), SlidepuzzleStyle.dp(this, 16), SlidepuzzleStyle.dp(this, 8));
        linearLayout.setBackground(SlidepuzzleStyle.pill(this, SlidepuzzleStyle.PRIMARY));
        linearLayout.addView(SlidepuzzleStyle.textBold(this, str, 12.0f, SlidepuzzleStyle.TEXT));
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public View makeLevelCard(final int i, LevelData levelData) {
        final boolean z = levelData.unlocked;
        int i2 = CFG_SIZES[i];
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(SlidepuzzleStyle.dp(this, 24), SlidepuzzleStyle.dp(this, 24), SlidepuzzleStyle.dp(this, 24), SlidepuzzleStyle.dp(this, 24));
        if (z) {
            linearLayout.setBackground(SlidepuzzleStyle.tileGradient(this, 4.0f));
        } else {
            linearLayout.setBackground(SlidepuzzleStyle.roundedFill(this, 452984831, 4.0f));
        }
        linearLayout.addView(SlidepuzzleStyle.textBold(this, z ? "🎯" : "🔒", 28.0f, SlidepuzzleStyle.TEXT));
        linearLayout.addView(SlidepuzzleStyle.hGap(this, 20));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.addView(SlidepuzzleStyle.textBold(this, "STAGE " + CFG_NAMES[i], 18.0f, SlidepuzzleStyle.TEXT));
        linearLayout2.addView(SlidepuzzleStyle.text(this, i2 + "x" + i2 + " GRID", 12.0f, SlidepuzzleStyle.whiteF(0.7f), 0));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        if (z) {
            LinearLayout linearLayout3 = new LinearLayout(this);
            int i3 = 0;
            while (i3 < 3) {
                linearLayout3.addView(SlidepuzzleStyle.text(this, i3 < levelData.stars ? "★" : "☆", 16.0f, SlidepuzzleStyle.TEXT, 0));
                i3++;
            }
            linearLayout.addView(linearLayout3);
        }
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.calonsarjana.HaditsAtTirmidziTerjemahan.MainActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m186x350ace75(z, i, view);
            }
        });
        return linearLayout;
    }

    /* JADX INFO: renamed from: lambda$makeLevelCard$0$com-calonsarjana-HaditsAtTirmidziTerjemahan-MainActivity, reason: not valid java name */
    /* synthetic */ void m186x350ace75(boolean z, int i, View view) {
        if (z) {
            openPlay(i);
        }
    }

    private void performHaptic(int i) {
        FrameLayout frameLayout = this.root;
        if (frameLayout != null) {
            frameLayout.performHapticFeedback(i);
        }
    }

    private void openPlay(int i) {
        this.activeCfgIdx = i;
        this.won = false;
        this.moves = 0;
        this.seconds = 0;
        FrameLayout frameLayout = new FrameLayout(this);
        this.playShell = frameLayout;
        this.playOverlayVisible = true;
        frameLayout.setBackgroundColor(SlidepuzzleStyle.BG);
        int i2 = CFG_SIZES[i];
        initBoard(i2);
        this.playShell.addView(buildPlayColumn(i), new FrameLayout.LayoutParams(-1, -1));
        this.root.addView(this.playShell, new FrameLayout.LayoutParams(-1, -1));
        this.playShell.setScaleX(0.5f);
        this.playShell.setScaleY(0.5f);
        this.playShell.setAlpha(0.0f);
        this.playShell.animate().scaleX(1.0f).scaleY(1.0f).alpha(1.0f).setDuration(400L).start();
        startPlayTimer();
        refreshBoardUi(i2);
    }

    private LinearLayout buildPlayColumn(int i) {
        int iDp = SlidepuzzleStyle.dp(this, 24);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(iDp, iDp, iDp, iDp);
        RelativeLayout relativeLayout = new RelativeLayout(this);
        TextView textViewTextBold = SlidepuzzleStyle.textBold(this, "↩ BACK", 16.0f, -429290);
        textViewTextBold.setOnClickListener(new View.OnClickListener() { // from class: com.calonsarjana.HaditsAtTirmidziTerjemahan.MainActivity$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m183xa27338c2(view);
            }
        });
        relativeLayout.addView(textViewTextBold);
        TextView textViewTextBold2 = SlidepuzzleStyle.textBold(this, "STAGE " + CFG_NAMES[i], 20.0f, SlidepuzzleStyle.TEXT);
        RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-2, -2);
        layoutParams.addRule(13);
        relativeLayout.addView(textViewTextBold2, layoutParams);
        linearLayout.addView(relativeLayout, new LinearLayout.LayoutParams(-1, -2));
        linearLayout.addView(SlidepuzzleStyle.vSpacer(this, 32));
        final FrameLayout frameLayout = new FrameLayout(this);
        int i2 = 0;
        float f = 1.0f;
        linearLayout.addView(frameLayout, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        final FrameLayout frameLayout2 = new FrameLayout(this);
        final int i3 = CFG_SIZES[i];
        GridLayout gridLayout = new GridLayout(this);
        gridLayout.setColumnCount(i3);
        gridLayout.setRowCount(i3);
        int i4 = i3 * i3;
        this.tileCells = new View[i4];
        final int i5 = 0;
        while (i5 < i4) {
            TextView textView = new TextView(this);
            textView.setGravity(17);
            textView.setOnClickListener(new View.OnClickListener() { // from class: com.calonsarjana.HaditsAtTirmidziTerjemahan.MainActivity$$ExternalSyntheticLambda5
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    this.f$0.m184x2f604fe1(i5, i3, view);
                }
            });
            GridLayout.LayoutParams layoutParams2 = new GridLayout.LayoutParams(GridLayout.spec(i5 / i3, f), GridLayout.spec(i5 % i3, f));
            layoutParams2.width = i2;
            layoutParams2.height = i2;
            layoutParams2.setMargins(SlidepuzzleStyle.dp(this, 4), SlidepuzzleStyle.dp(this, 4), SlidepuzzleStyle.dp(this, 4), SlidepuzzleStyle.dp(this, 4));
            gridLayout.addView(textView, layoutParams2);
            this.tileCells[i5] = textView;
            i5++;
            i2 = 0;
            f = 1.0f;
        }
        frameLayout2.addView(gridLayout, new FrameLayout.LayoutParams(-1, -1));
        frameLayout.addView(frameLayout2);
        frameLayout.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.calonsarjana.HaditsAtTirmidziTerjemahan.MainActivity$$ExternalSyntheticLambda6
            @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
            public final void onGlobalLayout() {
                MainActivity.lambda$buildPlayColumn$3(frameLayout, frameLayout2);
            }
        });
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(17);
        linearLayout2.setPadding(0, iDp, 0, 0);
        LinearLayout linearLayout3 = topStatChipPlaceholders();
        this.tvMovesChip = (TextView) linearLayout3.getTag();
        linearLayout2.addView(linearLayout3);
        linearLayout2.addView(SlidepuzzleStyle.hGap(this, 16));
        LinearLayout linearLayout4 = topStatChipPlaceholdersTime();
        this.tvSecondsChip = (TextView) linearLayout4.getTag();
        linearLayout2.addView(linearLayout4);
        linearLayout.addView(linearLayout2);
        refreshPlayHeaderStats();
        return linearLayout;
    }

    /* JADX INFO: renamed from: lambda$buildPlayColumn$1$com-calonsarjana-HaditsAtTirmidziTerjemahan-MainActivity, reason: not valid java name */
    /* synthetic */ void m183xa27338c2(View view) {
        dismissPlayOverlay();
    }

    /* JADX INFO: renamed from: lambda$buildPlayColumn$2$com-calonsarjana-HaditsAtTirmidziTerjemahan-MainActivity, reason: not valid java name */
    /* synthetic */ void m184x2f604fe1(int i, int i2, View view) {
        onTileTap(i, i2);
    }

    static /* synthetic */ void lambda$buildPlayColumn$3(FrameLayout frameLayout, FrameLayout frameLayout2) {
        int iMin = Math.min(frameLayout.getWidth(), frameLayout.getHeight());
        if (iMin > 0) {
            FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) frameLayout2.getLayoutParams();
            layoutParams.width = iMin;
            layoutParams.height = iMin;
            layoutParams.gravity = 17;
            frameLayout2.setLayoutParams(layoutParams);
        }
    }

    private LinearLayout topStatChipPlaceholders() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setPadding(SlidepuzzleStyle.dp(this, 16), SlidepuzzleStyle.dp(this, 8), SlidepuzzleStyle.dp(this, 16), SlidepuzzleStyle.dp(this, 8));
        linearLayout.setBackground(SlidepuzzleStyle.pill(this, 452984831));
        TextView textViewTextBold = SlidepuzzleStyle.textBold(this, "0", 16.0f, SlidepuzzleStyle.TEXT);
        linearLayout.addView(SlidepuzzleStyle.text(this, "MOVES: ", 12.0f, SlidepuzzleStyle.whiteF(0.5f), 0));
        linearLayout.addView(textViewTextBold);
        linearLayout.setTag(textViewTextBold);
        return linearLayout;
    }

    private LinearLayout topStatChipPlaceholdersTime() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setPadding(SlidepuzzleStyle.dp(this, 16), SlidepuzzleStyle.dp(this, 8), SlidepuzzleStyle.dp(this, 16), SlidepuzzleStyle.dp(this, 8));
        linearLayout.setBackground(SlidepuzzleStyle.pill(this, 452984831));
        TextView textViewTextBold = SlidepuzzleStyle.textBold(this, "0s", 16.0f, SlidepuzzleStyle.TEXT);
        linearLayout.addView(SlidepuzzleStyle.text(this, "TIME: ", 12.0f, SlidepuzzleStyle.whiteF(0.5f), 0));
        linearLayout.addView(textViewTextBold);
        linearLayout.setTag(textViewTextBold);
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshPlayHeaderStats() {
        TextView textView = this.tvMovesChip;
        if (textView != null) {
            textView.setText(String.format(Locale.US, TimeModel.NUMBER_FORMAT, Integer.valueOf(this.moves)));
        }
        TextView textView2 = this.tvSecondsChip;
        if (textView2 != null) {
            textView2.setText(String.format(Locale.US, "%ds", Integer.valueOf(this.seconds)));
        }
    }

    private void startPlayTimer() {
        this.handler.removeCallbacks(this.tickRunnable);
        this.handler.postDelayed(this.tickRunnable, 1000L);
    }

    private void cancelPlayTimer() {
        this.handler.removeCallbacks(this.tickRunnable);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void dismissPlayOverlay() {
        cancelPlayTimer();
        cancelWinDialogRunnable();
        FrameLayout frameLayout = this.playShell;
        if (frameLayout != null) {
            this.root.removeView(frameLayout);
            this.playShell = null;
        }
        this.playOverlayVisible = false;
        this.tvMovesChip = null;
        this.tvSecondsChip = null;
        this.tileCells = null;
        loadLevels();
        ensureLevelCount();
        ensureFirstLevelPlayable();
        showHome();
    }

    private void cancelWinDialogRunnable() {
        Runnable runnable = this.pendingWinDialog;
        if (runnable != null) {
            this.handler.removeCallbacks(runnable);
            this.pendingWinDialog = null;
        }
    }

    private void initBoard(int i) {
        int i2 = i * i;
        this.tiles = new int[i2];
        for (int i3 = 0; i3 < i2; i3++) {
            this.tiles[i3] = i3;
        }
        this.emptyIdx = 0;
        for (int i4 = 0; i4 < i2 * 50; i4++) {
            List<Integer> listNeighbors = neighbors(this.emptyIdx, i);
            int iIntValue = listNeighbors.get(this.rand.nextInt(listNeighbors.size())).intValue();
            int[] iArr = this.tiles;
            iArr[this.emptyIdx] = iArr[iIntValue];
            iArr[iIntValue] = 0;
            this.emptyIdx = iIntValue;
        }
        this.moves = 0;
    }

    private List<Integer> neighbors(int i, int i2) {
        int i3 = i / i2;
        int i4 = i % i2;
        ArrayList arrayList = new ArrayList(4);
        if (i3 > 0) {
            arrayList.add(Integer.valueOf(((i3 - 1) * i2) + i4));
        }
        int i5 = i2 - 1;
        if (i3 < i5) {
            arrayList.add(Integer.valueOf(((i3 + 1) * i2) + i4));
        }
        if (i4 > 0) {
            arrayList.add(Integer.valueOf((i3 * i2) + (i4 - 1)));
        }
        if (i4 < i5) {
            arrayList.add(Integer.valueOf((i3 * i2) + i4 + 1));
        }
        return arrayList;
    }

    private void onTileTap(int i, int i2) {
        if (!this.won && neighbors(this.emptyIdx, i2).contains(Integer.valueOf(i))) {
            performHaptic(4);
            pulseTile(this.tileCells[i]);
            int[] iArr = this.tiles;
            iArr[this.emptyIdx] = iArr[i];
            iArr[i] = 0;
            this.emptyIdx = i;
            this.moves++;
            refreshPlayHeaderStats();
            refreshBoardUi(i2);
            checkWin(i2);
        }
    }

    private void pulseTile(View view) {
        if (view == null) {
            return;
        }
        ObjectAnimator objectAnimatorOfPropertyValuesHolder = ObjectAnimator.ofPropertyValuesHolder(view, PropertyValuesHolder.ofFloat((Property<?, Float>) View.SCALE_X, 1.0f, 0.94f, 1.0f), PropertyValuesHolder.ofFloat((Property<?, Float>) View.SCALE_Y, 1.0f, 0.94f, 1.0f));
        objectAnimatorOfPropertyValuesHolder.setDuration(150L);
        objectAnimatorOfPropertyValuesHolder.start();
    }

    private void refreshBoardUi(int i) {
        if (this.tileCells == null) {
            return;
        }
        float f = i <= 4 ? 24.0f : 18.0f;
        for (int i2 = 0; i2 < i * i; i2++) {
            TextView textView = (TextView) this.tileCells[i2];
            int i3 = this.tiles[i2];
            if (i3 == 0) {
                textView.setText("");
                textView.setBackground(SlidepuzzleStyle.roundedFill(this, 234881023, 4.0f));
            } else {
                textView.setText(String.valueOf(i3));
                textView.setTextColor(SlidepuzzleStyle.TEXT);
                textView.setTextSize(2, f);
                textView.setTypeface(Typeface.SERIF, 1);
                textView.setBackground(this.won ? SlidepuzzleStyle.winGradient(this, 4.0f) : SlidepuzzleStyle.tileGradient(this, 4.0f));
            }
        }
    }

    private void checkWin(final int i) {
        int i2;
        int i3 = 0;
        do {
            int[] iArr = this.tiles;
            if (i3 < iArr.length - 1) {
                i2 = iArr[i3];
                i3++;
            } else {
                if (iArr[iArr.length - 1] != 0) {
                    return;
                }
                this.won = true;
                cancelPlayTimer();
                performHaptic(0);
                applyWinToLevel(this.activeCfgIdx, this.moves, this.seconds);
                refreshBoardUi(i);
                cancelWinDialogRunnable();
                Runnable runnable = new Runnable() { // from class: com.calonsarjana.HaditsAtTirmidziTerjemahan.MainActivity$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        this.f$0.m185xbeea0c49(i);
                    }
                };
                this.pendingWinDialog = runnable;
                this.handler.postDelayed(runnable, 400L);
                return;
            }
        } while (i2 == i3);
    }

    private void applyWinToLevel(int i, int i2, int i3) {
        LevelData levelData = this.levelDataList.get(i);
        if (levelData.bestMoves == 0 || i2 < levelData.bestMoves) {
            levelData.bestMoves = i2;
        }
        if (levelData.bestTime == 0 || i3 < levelData.bestTime) {
            levelData.bestTime = i3;
        }
        int i4 = CFG_SIZES[i];
        int i5 = i4 * i4 * 3;
        if (i2 <= i5) {
            levelData.stars = 3;
        } else if (i2 <= i5 * 2 && levelData.stars < 2) {
            levelData.stars = 2;
        } else if (levelData.stars < 1) {
            levelData.stars = 1;
        }
        int i6 = i + 1;
        if (i6 < this.levelDataList.size()) {
            this.levelDataList.get(i6).unlocked = true;
        }
        saveLevels();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: showWinDialog, reason: merged with bridge method [inline-methods] */
    public void m185xbeea0c49(final int i) {
        this.pendingWinDialog = null;
        if (!this.playOverlayVisible || this.playShell == null) {
            return;
        }
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setPadding(SlidepuzzleStyle.dp(this, 32), SlidepuzzleStyle.dp(this, 32), SlidepuzzleStyle.dp(this, 32), SlidepuzzleStyle.dp(this, 32));
        linearLayout.setBackground(SlidepuzzleStyle.roundedFill(this, -14937072, 4.0f));
        linearLayout.addView(SlidepuzzleStyle.textBold(this, "PUZZLE SOLVED", 24.0f, -429290));
        linearLayout.addView(SlidepuzzleStyle.vSpacer(this, 24));
        linearLayout.addView(winBadge(String.valueOf(this.moves), "MOVES"));
        linearLayout.addView(SlidepuzzleStyle.vSpacer(this, 12));
        linearLayout.addView(winBadge(this.seconds + "s", "TIME"));
        linearLayout.addView(SlidepuzzleStyle.vSpacer(this, 32));
        TextView textViewTextBold = SlidepuzzleStyle.textBold(this, "PLAY AGAIN", 16.0f, SlidepuzzleStyle.TEXT);
        textViewTextBold.setPadding(SlidepuzzleStyle.dp(this, 40), SlidepuzzleStyle.dp(this, 16), SlidepuzzleStyle.dp(this, 40), SlidepuzzleStyle.dp(this, 16));
        textViewTextBold.setBackground(SlidepuzzleStyle.pill(this, -429290));
        textViewTextBold.setOnClickListener(new View.OnClickListener() { // from class: com.calonsarjana.HaditsAtTirmidziTerjemahan.MainActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m187x3678ce0f(i, view);
            }
        });
        linearLayout.addView(textViewTextBold);
        TextView textViewTextBold2 = SlidepuzzleStyle.textBold(this, "MAIN MENU", 14.0f, SlidepuzzleStyle.TEXT_DIM);
        textViewTextBold2.setPadding(SlidepuzzleStyle.dp(this, 20), SlidepuzzleStyle.dp(this, 16), SlidepuzzleStyle.dp(this, 20), SlidepuzzleStyle.dp(this, 16));
        textViewTextBold2.setOnClickListener(new View.OnClickListener() { // from class: com.calonsarjana.HaditsAtTirmidziTerjemahan.MainActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                this.f$0.m188xc365e52e(view);
            }
        });
        linearLayout.addView(textViewTextBold2);
        AlertDialog alertDialogCreate = new AlertDialog.Builder(this).setView(linearLayout).create();
        this.winDlg = alertDialogCreate;
        alertDialogCreate.setCanceledOnTouchOutside(false);
        this.winDlg.show();
        if (this.winDlg.getWindow() != null) {
            this.winDlg.getWindow().setBackgroundDrawable(new ColorDrawable(0));
        }
    }

    /* JADX INFO: renamed from: lambda$showWinDialog$5$com-calonsarjana-HaditsAtTirmidziTerjemahan-MainActivity, reason: not valid java name */
    /* synthetic */ void m187x3678ce0f(int i, View view) {
        dismissWinAndRestart(i);
    }

    /* JADX INFO: renamed from: lambda$showWinDialog$6$com-calonsarjana-HaditsAtTirmidziTerjemahan-MainActivity, reason: not valid java name */
    /* synthetic */ void m188xc365e52e(View view) {
        AlertDialog alertDialog = this.winDlg;
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
        dismissPlayOverlay();
    }

    private void dismissWinAndRestart(int i) {
        AlertDialog alertDialog = this.winDlg;
        if (alertDialog != null) {
            alertDialog.dismiss();
        }
        this.won = false;
        this.moves = 0;
        this.seconds = 0;
        initBoard(i);
        refreshBoardUi(i);
        refreshPlayHeaderStats();
        startPlayTimer();
    }

    private LinearLayout winBadge(String str, String str2) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(17);
        linearLayout.addView(SlidepuzzleStyle.text(this, str2 + ": ", 14.0f, SlidepuzzleStyle.whiteF(0.5f), 0));
        linearLayout.addView(SlidepuzzleStyle.textBold(this, str, 18.0f, SlidepuzzleStyle.TEXT));
        return linearLayout;
    }
}
