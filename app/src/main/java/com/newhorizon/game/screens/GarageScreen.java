package com.newhorizon.game.screens;

import android.graphics.Color;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.newhorizon.game.MainActivity;
import com.newhorizon.game.R;
import com.newhorizon.game.data.Car;
import com.newhorizon.game.data.Catalog;
import com.newhorizon.game.data.Garage;
import com.newhorizon.game.data.PlayerProfile;
import com.newhorizon.game.ui.BackgroundView;
import com.newhorizon.game.ui.BitmapCache;
import com.newhorizon.game.ui.CarPainter;
import com.newhorizon.game.ui.CarThumb;
import com.newhorizon.game.ui.DesignLayout;
import com.newhorizon.game.ui.GlassPanel;
import com.newhorizon.game.ui.Icons;
import com.newhorizon.game.ui.MenuButton;
import com.newhorizon.game.ui.Notice;
import com.newhorizon.game.ui.PlayerHud;
import com.newhorizon.game.ui.Slider;
import com.newhorizon.game.ui.StatRow;
import com.newhorizon.game.ui.Ui;

import java.util.Locale;

/**
 * The garage from design/garage_visual_customization.jpg. Changes are made to a draft of the car;
 * APPLY CHANGES pays for them and saves, BACK throws them away.
 */
public class GarageScreen extends Screen {
    private static final int OVERVIEW = 0, UPGRADES = 1, VISUAL = 2, TUNING = 3, MY_CARS = 4;
    private static final String[] SECTIONS = {"OVERVIEW", "UPGRADES", "VISUAL CUSTOMIZATION", "TUNING",
            "MY CARS"};
    private static final String[] VISUAL_ITEMS = {"LIVERY EDITOR", "BODY KIT", "PAINT SHOP", "WHEELS",
            "WINDOW TINT", "LICENSE PLATE"};

    private final Garage garage;
    private final PlayerProfile profile;
    private Car base;
    private Car draft;
    private int section = VISUAL;
    private int visualItem = -1;

    private final MenuButton[] sectionButtons = new MenuButton[SECTIONS.length];
    private final CarThumb[] thumbs = new CarThumb[3];
    private final int[] thumbCar = new int[3];
    private TextView title;
    private LinearLayout content;
    private TextView cardTitle, cardName, cardRating;
    private TextView cost;
    private MenuButton apply;
    private PlayerHud hud;
    private BackgroundView background;
    private CarPainter painter;

    public GarageScreen(MainActivity app) {
        super(app);
        garage = engine.getGarage();
        profile = engine.getProfile();
        base = garage.active();
        draft = base.copy();
    }

    @Override
    protected View create() {
        DesignLayout d = new DesignLayout(app);
        background = new BackgroundView(app, R.drawable.bg_garage).focus(0.85f, 0.5f).leftShade(0.5f);
        painter = new CarPainter(app.getResources(), background.getBitmap(), background::invalidate);
        background.overlay(painter);
        d.fill(background);

        d.put(Kit.emblem(app), 56, 34, 140, 112, Kit.S, Kit.S);
        Kit.header(d, app, "GARAGE");
        hud = Kit.hud(d, app);

        // Section list.
        d.put(new GlassPanel(app), 34, 122, 242, 498, Kit.S, Kit.C);
        float[] ys = {184, 242, 300, 358, 396};
        float[] hs = {52, 52, 52, 34, 34};
        for (int i = 0; i < SECTIONS.length; i++) {
            final int index = i;
            MenuButton b = new MenuButton(app, SECTIONS[i], i < 3 ? MenuButton.LIST : MenuButton.SMALL)
                    .accent(i < 3);
            b.onTap(() -> showSection(index));
            sectionButtons[i] = b;
            d.put(b, 50, ys[i], 222, hs[i], Kit.S, Kit.C);
        }

        // Section contents.
        d.put(new GlassPanel(app), 304, 122, 276, 498, Kit.S, Kit.C);
        title = Ui.text(app, "", 25, Ui.TEXT, Ui.HEAVY);
        title.setSingleLine(true);
        d.put(title, 316, 132, 260, 40, Kit.S, Kit.C);
        content = Kit.list(d, 316, 182, 252, 426, Kit.S);

        // "Currently editing" card.
        d.put(new GlassPanel(app), 738, 138, 262, 122, Kit.E, Kit.S);
        cardTitle = Ui.text(app, "CURRENTLY EDITING:", 16, Ui.TEXT, Ui.HEAVY);
        d.put(cardTitle, 752, 150, 240, 24, Kit.E, Kit.S);
        cardName = Ui.text(app, "", 22, Ui.TEXT, Ui.HEAVY);
        cardName.setSingleLine(true);
        d.put(cardName, 752, 176, 244, 34, Kit.E, Kit.S);
        cardRating = Ui.text(app, "", 17, Ui.TEXT, Ui.HEAVY);
        d.put(cardRating, 752, 218, 240, 30, Kit.E, Kit.S);

        // Other cars.
        d.put(new GlassPanel(app), 1196, 440, 146, 182, Kit.E, Kit.C);
        for (int i = 0; i < thumbs.length; i++) {
            final int slot = i;
            CarThumb t = new CarThumb(app);
            t.setOnClickListener(v -> switchCar(thumbCar[slot]));
            thumbs[i] = t;
            d.put(t, 1204, 448 + i * 58, 130, 52, Kit.E, Kit.C);
        }

        cost = Ui.text(app, "", 17, Ui.CYAN, Ui.HEAVY);
        cost.setGravity(Gravity.CENTER);
        d.put(cost, 886, 626, 286, 28, Kit.C, Kit.E);
        MenuButton back = new MenuButton(app, "BACK", MenuButton.ACTION).accent(true);
        back.onTap(app::goBack);
        d.put(back, 556, 660, 266, 70, Kit.C, Kit.E);
        apply = new MenuButton(app, "APPLY CHANGES", MenuButton.ACTION);
        apply.onTap(this::applyChanges);
        d.put(apply, 886, 660, 286, 70, Kit.C, Kit.E);

        showSection(section);
        return d;
    }

    @Override
    public void onShow() {
        hud.refresh();
    }

    @Override
    public boolean onBack() {
        if (section == VISUAL && visualItem >= 0) {
            visualItem = -1;
            rebuild(false);
            return true;
        }
        if (!draft.sameAs(base)) {
            draft = base.copy();
            Notice.show(app, "CHANGES DISCARDED");
            rebuild(true);
            return true;
        }
        return false;
    }

    private void showSection(int index) {
        section = index;
        visualItem = -1;
        for (int i = 0; i < sectionButtons.length; i++) {
            sectionButtons[i].setSelected(i == index);
        }
        rebuild(false);
    }

    private void switchCar(int index) {
        if (!draft.sameAs(base)) {
            Notice.show(app, "APPLY OR DISCARD CHANGES FIRST");
            return;
        }
        garage.setActive(index);
        base = garage.active();
        draft = base.copy();
        rebuild(false);
    }

    private void applyChanges() {
        if (draft.sameAs(base)) {
            Notice.show(app, "NO CHANGES TO APPLY");
            return;
        }
        long price = draft.costFrom(base);
        if (!profile.spendCash(price)) {
            Notice.show(app, "NOT ENOUGH CASH: $" + Ui.money(price - profile.getCash()) + " SHORT");
            return;
        }
        base.copyFrom(draft);
        garage.save(base);
        profile.addXp((int) Math.min(5000, price / 20));
        hud.refresh();
        Notice.show(app, price > 0 ? "CHANGES APPLIED  -$" + Ui.money(price) : "CHANGES APPLIED");
        rebuild(true);
    }

    /** Redraws the contents for the current section; keeps the scroll position if asked. */
    private void rebuild(boolean keepScroll) {
        ScrollView scroll = (ScrollView) content.getParent();
        int y = keepScroll ? scroll.getScrollY() : 0;
        content.removeAllViews();
        switch (section) {
            case OVERVIEW:
                buildOverview();
                break;
            case UPGRADES:
                buildUpgrades();
                break;
            case TUNING:
                buildTuning();
                break;
            case MY_CARS:
                buildMyCars();
                break;
            default:
                if (visualItem < 0) {
                    buildVisualList();
                } else {
                    buildVisualOptions();
                }
                break;
        }
        scroll.post(() -> scroll.scrollTo(0, y));
        refreshCommon();
    }

    private void refreshCommon() {
        boolean dirty = !draft.sameAs(base);
        long price = draft.costFrom(base);
        cost.setText(dirty ? (price > 0 ? "COST  $" + Ui.money(price) : "NO COST") : "");
        apply.dim(!dirty);
        apply.accent(dirty);

        cardName.setText(draft.category);
        String label;
        String grade;
        if (section == UPGRADES || section == TUNING || section == OVERVIEW) {
            label = "CLASS: ";
            grade = draft.performanceClass();
        } else {
            label = "VISUAL RATING: ";
            grade = draft.visualRating();
        }
        SpannableString s = new SpannableString(label + grade);
        s.setSpan(new ForegroundColorSpan(Ui.GREEN), label.length(), s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        cardRating.setText(s);

        int slot = 0;
        for (int i = 0; i < garage.size() && slot < thumbs.length; i++) {
            if (i == garage.activeIndex()) continue;
            thumbCar[slot] = i;
            thumbs[slot].setBitmap(BitmapCache.get(app.getResources(), garage.get(i).thumbnail));
            thumbs[slot].setContentDescription(garage.get(i).name);
            slot++;
        }

        int color = Catalog.PAINTS[draft.paint].color;
        painter.setColor(draft.paint == 0 ? CarPainter.ORIGINAL : color);
    }

    // --- Sections ---

    private void buildOverview() {
        title.setText(draft.name);
        Kit.row(content, new StatRow(app, "CATEGORY", draft.category.replace("PERFORMANCE ", ""), 0).noBar(), 34, 0);
        Kit.row(content, new StatRow(app, "POWER", draft.power() + " HP", draft.power() / 1400f), 50, 6);
        Kit.row(content, new StatRow(app, "TOP SPEED", draft.topSpeed() + " KM/H", draft.topSpeed() / 420f), 50, 6);
        Kit.row(content, new StatRow(app, "0-100 KM/H", draft.accelText(), (6f - draft.accel()) / 4.4f), 50, 6);
        Kit.row(content, new StatRow(app, "HANDLING", Math.round(draft.handling() * 100) + " / 100",
                draft.handling()), 50, 6);
        Kit.row(content, new StatRow(app, "PAINT", Catalog.PAINTS[draft.paint].name, 0).noBar(), 34, 10);
        Kit.row(content, new StatRow(app, "PLATE", draft.plate, 0).noBar(), 34, 2);
        Kit.row(content, new StatRow(app, "VISUAL RATING", draft.visualRating(), 0).noBar(), 34, 2);
    }

    private void buildUpgrades() {
        title.setText("UPGRADES");
        for (int i = 0; i < Catalog.UPGRADES.length; i++) {
            final int part = i;
            int level = draft.upgrades[i];
            String price = level >= Catalog.MAX_UPGRADE ? "MAX"
                    : Kit.shortPrice(Catalog.upgradePrice(i, level));
            MenuButton b = new MenuButton(app, Catalog.UPGRADES[i], MenuButton.SMALL)
                    .detail(pips(level) + "  " + price);
            b.setSelected(level > base.upgrades[i]);
            b.onTap(() -> {
                if (draft.upgrades[part] >= Catalog.MAX_UPGRADE) {
                    Notice.show(app, Catalog.UPGRADES[part] + " IS FULLY UPGRADED");
                    return;
                }
                draft.upgrades[part]++;
                rebuild(true);
            });
            b.setOnLongClickListener(v -> {
                if (draft.upgrades[part] > base.upgrades[part]) {
                    draft.upgrades[part]--;
                    rebuild(true);
                }
                return true;
            });
            Kit.row(content, b, 50, 7);
        }
        hint("TAP TO ADD A LEVEL  •  HOLD TO REMOVE");
    }

    private static String pips(int level) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < Catalog.MAX_UPGRADE; i++) {
            b.append(i < level ? '■' : '□');
        }
        return b.toString();
    }

    private void buildVisualList() {
        title.setText("VISUAL CUSTOMIZATION");
        for (int i = 0; i < VISUAL_ITEMS.length; i++) {
            final int item = i;
            MenuButton b = new MenuButton(app, VISUAL_ITEMS[i], MenuButton.LIST)
                    .accent(i == 0 || i == VISUAL_ITEMS.length - 1);
            b.setSelected(i == 0);
            b.onTap(() -> {
                visualItem = item;
                rebuild(false);
            });
            Kit.row(content, b, 60, 8);
        }
    }

    private void buildVisualOptions() {
        title.setText(VISUAL_ITEMS[visualItem]);
        MenuButton back = new MenuButton(app, "VISUAL CUSTOMIZATION", MenuButton.SMALL).iconLeft(Icons.BACK);
        back.dim(true);
        back.onTap(() -> {
            visualItem = -1;
            rebuild(false);
        });
        Kit.row(content, back, 40, 0);
        switch (visualItem) {
            case 0:
                options(Catalog.LIVERIES, Catalog.LIVERY_PRICES, draft.livery, base.livery, null,
                        i -> draft.livery = i);
                break;
            case 1:
                options(Catalog.BODY_KITS, Catalog.BODY_KIT_PRICES, draft.bodyKit, base.bodyKit, null,
                        i -> draft.bodyKit = i);
                break;
            case 2: {
                String[] names = new String[Catalog.PAINTS.length];
                long[] prices = new long[names.length];
                int[] colors = new int[names.length];
                for (int i = 0; i < names.length; i++) {
                    names[i] = Catalog.PAINTS[i].name;
                    prices[i] = Catalog.PAINTS[i].price;
                    colors[i] = Catalog.PAINTS[i].color;
                }
                options(names, prices, draft.paint, base.paint, colors, i -> draft.paint = i);
                break;
            }
            case 3:
                options(Catalog.WHEELS, Catalog.WHEEL_PRICES, draft.wheels, base.wheels, null,
                        i -> draft.wheels = i);
                break;
            case 4:
                options(Catalog.TINTS, Catalog.TINT_PRICES, draft.tint, base.tint, null, i -> draft.tint = i);
                break;
            default: {
                Kit.row(content, new StatRow(app, "CURRENT PLATE", draft.plate, 0).noBar(), 44, 10);
                MenuButton edit = new MenuButton(app, "EDIT PLATE", MenuButton.LIST)
                        .detail(Kit.shortPrice(Catalog.PLATE_PRICE)).accent(true);
                edit.onTap(() -> Kit.askText(app, "License plate", draft.plate, 8, true, text -> {
                    draft.plate = text;
                    rebuild(true);
                }));
                Kit.row(content, edit, 56, 8);
                if (!draft.plate.equals(base.plate)) {
                    MenuButton reset = new MenuButton(app, "KEEP " + base.plate, MenuButton.SMALL);
                    reset.onTap(() -> {
                        draft.plate = base.plate;
                        rebuild(true);
                    });
                    Kit.row(content, reset, 44, 8);
                }
                break;
            }
        }
    }

    private interface Choose {
        void pick(int index);
    }

    private void options(String[] names, long[] prices, int current, int owned, int[] swatches, Choose choose) {
        for (int i = 0; i < names.length; i++) {
            final int index = i;
            MenuButton b = new MenuButton(app, names[i], MenuButton.SMALL)
                    .detail(i == owned ? "OWNED" : Kit.shortPrice(prices[i]));
            if (swatches != null) {
                b.swatch(swatches[i]);
            }
            b.setSelected(i == current);
            b.onTap(() -> {
                choose.pick(index);
                rebuild(true);
            });
            Kit.row(content, b, 48, 7);
        }
    }

    private void buildTuning() {
        title.setText("TUNING");
        for (int i = 0; i < Catalog.TUNING.length; i++) {
            final int k = i;
            LinearLayout block = new LinearLayout(app);
            block.setOrientation(LinearLayout.VERTICAL);
            LinearLayout labels = new LinearLayout(app);
            TextView name = Ui.text(app, Catalog.TUNING[i], 16, Ui.TEXT, Ui.HEAVY);
            labels.addView(name, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1));
            TextView ends = Ui.text(app, Catalog.TUNING_ENDS[i][0] + " / " + Catalog.TUNING_ENDS[i][1], 12,
                    Ui.TEXT_DIM, Ui.BOLD);
            labels.addView(ends, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.MATCH_PARENT));
            block.addView(labels, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.ipx(24)));
            Slider s = new Slider(app, draft.tuning[i], 0, v -> {
                draft.tuning[k] = v;
                refreshCommon();
            });
            block.addView(s, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, Ui.ipx(28)));
            Kit.row(content, block, 56, 10);
        }
        MenuButton reset = new MenuButton(app, "RESET TO DEFAULT", MenuButton.SMALL);
        reset.onTap(() -> {
            java.util.Arrays.fill(draft.tuning, 0.5f);
            rebuild(true);
        });
        Kit.row(content, reset, 42, 12);
    }

    private void buildMyCars() {
        title.setText("MY CARS");
        for (int i = 0; i < garage.size(); i++) {
            final int index = i;
            Car car = garage.get(i);
            MenuButton b = new MenuButton(app, car.name, MenuButton.LIST)
                    .detail(i == garage.activeIndex() ? "ACTIVE" : "CLASS " + car.performanceClass());
            b.setSelected(i == garage.activeIndex());
            b.onTap(() -> switchCar(index));
            Kit.row(content, b, 56, 8);
        }
        hint(String.format(Locale.US, "%d CARS IN GARAGE", garage.size()));
    }

    private void hint(String text) {
        TextView t = Ui.text(app, text, 13, Ui.TEXT_DIM, Ui.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setTextColor(Color.argb(200, 170, 180, 190));
        Kit.row(content, t, 30, 8);
    }
}
