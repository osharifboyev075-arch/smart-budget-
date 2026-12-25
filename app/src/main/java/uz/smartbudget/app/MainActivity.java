package uz.smartbudget.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String PREFS = "smart_budget_data";
    private static final String KEY_ITEMS = "items";
    private final int ink = Color.rgb(26, 39, 54);
    private final int green = Color.rgb(24, 145, 100);
    private final int muted = Color.rgb(105, 119, 132);
    private LinearLayout root, list;
    private TextView balanceText, incomeText, expenseText, emptyText;
    private JSONArray items;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(15, 91, 67));
        getWindow().setNavigationBarColor(Color.rgb(15, 91, 67));
        loadItems();
        buildScreen();
        refresh();
    }

    private void loadItems() {
        String raw = getSharedPreferences(PREFS, MODE_PRIVATE).getString(KEY_ITEMS, "[]");
        try { items = new JSONArray(raw); } catch (Exception e) { items = new JSONArray(); }
    }

    private void saveItems() {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putString(KEY_ITEMS, items.toString()).apply();
    }

    private String money(double amount) {
        return NumberFormat.getNumberInstance(new Locale("uz", "UZ")).format(amount) + " so'm";
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(18), dp(16), dp(18), dp(16));
        c.setBackgroundColor(Color.WHITE);
        return c;
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.rgb(244, 247, 246));
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(24));
        scroll.addView(root);
        setContentView(scroll);

        TextView title = text("Smart Budget", 27, ink, true);
        root.addView(title);
        TextView subtitle = text("Pul boshqaruvi — oddiy va qulay", 14, muted, false);
        LinearLayout.LayoutParams subParams = params(-1, -2);
        subParams.bottomMargin = dp(18);
        root.addView(subtitle, subParams);

        LinearLayout balance = card();
        balance.setBackgroundColor(Color.rgb(20, 112, 81));
        TextView label = text("UMUMIY QOLDIQ", 12, Color.rgb(220, 245, 235), true);
        balanceText = text("0 so'm", 29, Color.WHITE, true);
        balance.addView(label);
        LinearLayout.LayoutParams bp = params(-1, -2); bp.bottomMargin = dp(14);
        root.addView(balance, bp);
        balance.addView(balanceText);

        LinearLayout totals = new LinearLayout(this);
        totals.setOrientation(LinearLayout.HORIZONTAL);
        incomeText = text("Kirim\n0 so'm", 15, green, true);
        expenseText = text("Chiqim\n0 so'm", 15, Color.rgb(196, 82, 72), true);
        incomeText.setGravity(Gravity.CENTER_VERTICAL);
        expenseText.setGravity(Gravity.CENTER_VERTICAL);
        totals.addView(incomeText, new LinearLayout.LayoutParams(0, dp(76), 1));
        totals.addView(expenseText, new LinearLayout.LayoutParams(0, dp(76), 1));
        root.addView(totals);

        TextView actionsTitle = text("Yangi yozuv", 19, ink, true);
        LinearLayout.LayoutParams at = params(-1, -2); at.topMargin = dp(4); at.bottomMargin = dp(10);
        root.addView(actionsTitle, at);
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        Button addIncome = button("+ Kirim", green);
        Button addExpense = button("− Chiqim", Color.rgb(190, 75, 67));
        actions.addView(addIncome, new LinearLayout.LayoutParams(0, dp(50), 1));
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(0, dp(50), 1); ep.leftMargin = dp(10);
        actions.addView(addExpense, ep);
        root.addView(actions);
        addIncome.setOnClickListener(v -> showAddDialog(true));
        addExpense.setOnClickListener(v -> showAddDialog(false));

        TextView historyTitle = text("Oxirgi operatsiyalar", 19, ink, true);
        LinearLayout.LayoutParams ht = params(-1, -2); ht.topMargin = dp(24); ht.bottomMargin = dp(10);
        root.addView(historyTitle, ht);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        root.addView(list);
        emptyText = text("Hozircha yozuv yo'q. Birinchi kirim yoki chiqimni qo'shing.", 14, muted, false);
        emptyText.setPadding(dp(4), dp(12), dp(4), dp(12));
        root.addView(emptyText);
        TextView note = text("Ma'lumotlaringiz faqat shu telefonda saqlanadi.", 12, muted, false);
        note.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams np = params(-1, -2); np.topMargin = dp(22);
        root.addView(note, np);
    }

    private Button button(String label, int color) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
        return b;
    }

    private LinearLayout.LayoutParams params(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    private void showAddDialog(boolean income) {
        LinearLayout form = new LinearLayout(this);
        form.setPadding(dp(8), dp(8), dp(8), 0);
        form.setOrientation(LinearLayout.VERTICAL);
        EditText amount = new EditText(this);
        amount.setHint("Summa (so'm)");
        amount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        form.addView(amount);
        EditText description = new EditText(this);
        description.setHint("Izoh (masalan: oziq-ovqat)");
        form.addView(description);
        new AlertDialog.Builder(this)
            .setTitle(income ? "Kirim qo'shish" : "Chiqim qo'shish")
            .setView(form)
            .setNegativeButton("Bekor qilish", null)
            .setPositiveButton("Saqlash", (dialog, which) -> {
                String raw = amount.getText().toString().trim().replace(',', '.');
                try {
                    double value = Double.parseDouble(raw);
                    if (value <= 0 || value > 1.0e12) throw new NumberFormatException();
                    JSONObject item = new JSONObject();
                    item.put("income", income);
                    item.put("amount", value);
                    item.put("description", description.getText().toString().trim());
                    item.put("time", System.currentTimeMillis());
                    items.put(item);
                    saveItems();
                    refresh();
                } catch (Exception e) {
                    new AlertDialog.Builder(this).setMessage("Summani to'g'ri kiriting.").setPositiveButton("OK", null).show();
                }
            }).show();
    }

    private void refresh() {
        double income = 0, expense = 0;
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            double value = item.optDouble("amount", 0);
            if (item.optBoolean("income")) income += value; else expense += value;
        }
        balanceText.setText(money(income - expense));
        incomeText.setText("KIRIM\n" + money(income));
        expenseText.setText("CHIQIM\n" + money(expense));
        list.removeAllViews();
        emptyText.setVisibility(items.length() == 0 ? View.VISIBLE : View.GONE);
        for (int i = items.length() - 1; i >= 0; i--) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            boolean isIncome = item.optBoolean("income");
            String description = item.optString("description", "");
            if (description.isEmpty()) description = isIncome ? "Kirim" : "Chiqim";
            LinearLayout row = card();
            row.setOrientation(LinearLayout.HORIZONTAL);
            TextView name = text(description, 15, ink, true);
            TextView amount = text((isIncome ? "+ " : "− ") + money(item.optDouble("amount")), 14,
                    isIncome ? green : Color.rgb(196, 82, 72), true);
            row.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
            row.addView(amount);
            LinearLayout.LayoutParams rp = params(-1, -2); rp.bottomMargin = dp(8);
            list.addView(row, rp);
        }
    }
}
