package com.example.electricitybill;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public final class BottomNavigationHelper {

    public static final int CALCULATOR = 101;
    public static final int HISTORY = 102;
    public static final int ABOUT = 103;

    private BottomNavigationHelper() {
    }

    public static void setup(
            AppCompatActivity activity,
            int currentPage
    ) {
        View page = activity.findViewById(R.id.main);
        ViewGroup parent = (ViewGroup) page.getParent();

        // The wrapper handles screen edges for both the page and bar.
        ViewCompat.setOnApplyWindowInsetsListener(page, null);
        page.setPadding(0, 0, 0, 0);

        int position = parent.indexOfChild(page);
        ViewGroup.LayoutParams originalParams = page.getLayoutParams();
        parent.removeView(page);

        LinearLayout wrapper = new LinearLayout(activity);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setBackgroundColor(Color.parseColor("#E8F5E9"));

        parent.addView(wrapper, position, originalParams);

        // Page content occupies the space above the navigation bar.
        wrapper.addView(
                page,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        0,
                        1f
                )
        );

        BottomNavigationView navigation =
                new BottomNavigationView(activity);

        navigation.setBackgroundColor(Color.WHITE);
        navigation.setLabelVisibilityMode(
                NavigationBarView.LABEL_VISIBILITY_LABELED
        );

        ColorStateList colors = new ColorStateList(
                new int[][] {
                        new int[] { android.R.attr.state_checked },
                        new int[] {}
                },
                new int[] {
                        Color.parseColor("#1B5E20"),
                        Color.parseColor("#616161")
                }
        );

        navigation.setItemIconTintList(colors);
        navigation.setItemTextColor(colors);

        Menu menu = navigation.getMenu();

        menu.add(Menu.NONE, CALCULATOR, Menu.NONE, "Calculator")
                .setIcon(android.R.drawable.ic_menu_edit);

        menu.add(Menu.NONE, HISTORY, Menu.NONE, "History")
                .setIcon(android.R.drawable.ic_menu_recent_history);

        menu.add(Menu.NONE, ABOUT, Menu.NONE, "About")
                .setIcon(android.R.drawable.ic_menu_info_details);

        navigation.setSelectedItemId(currentPage);

        wrapper.addView(
                navigation,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                )
        );

        // Apply system-bar spacing once, around the whole screen.
        ViewCompat.setOnApplyWindowInsetsListener(
                wrapper, (view, windowInsets) -> {
                    Insets bars = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.displayCutout()
                    );

                    view.setPadding(
                            bars.left,
                            bars.top,
                            bars.right,
                            bars.bottom
                    );

                    return WindowInsetsCompat.CONSUMED;
                }
        );

        ViewCompat.requestApplyInsets(wrapper);

        navigation.setOnItemSelectedListener(item -> {
            int selectedPage = item.getItemId();

            if (selectedPage == currentPage) {
                return true;
            }

            Class<?> destination;

            if (selectedPage == CALCULATOR) {
                destination = MainActivity.class;
            } else if (selectedPage == HISTORY) {
                destination = HistoryActivity.class;
            } else if (selectedPage == ABOUT) {
                destination = AboutActivity.class;
            } else {
                return false;
            }

            Intent intent = new Intent(activity, destination);

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            activity.startActivity(intent);

            // Keep Calculator underneath the other main pages.
            if (currentPage != CALCULATOR) {
                activity.finish();
            }

            // Keep this page's tab selected when returning to it.
            return false;
        });
    }
}