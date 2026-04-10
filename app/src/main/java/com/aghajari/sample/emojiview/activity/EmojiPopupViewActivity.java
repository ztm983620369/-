package com.aghajari.sample.emojiview.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;

import com.aghajari.emojiview.AXEmojiManager;
import com.aghajari.emojiview.AXEmojiUtils;
import com.aghajari.emojiview.listener.SimplePopupAdapter;
import com.aghajari.emojiview.search.AXEmojiSearchView;
import com.aghajari.emojiview.view.AXEmojiEditText;
import com.aghajari.emojiview.view.AXEmojiPager;
import com.aghajari.emojiview.view.AXEmojiPopupLayout;
import com.aghajari.emojiview.view.AXEmojiTextView;
import com.aghajari.sample.emojiview.R;
import com.aghajari.sample.emojiview.UI;
import com.aghajari.sample.emojiview.customs.DualEmojiPagerLayout;

public class EmojiPopupViewActivity extends AppCompatActivity {
    AXEmojiPopupLayout layout;
    DualEmojiPagerLayout dualLayout;

    FrameLayout edtParent;
    AXEmojiEditText edt;
    AppCompatImageView emojiImg;
    AppCompatImageView plusImg;
    AXEmojiTextView textView;
    private boolean panelShowing = false;
    private boolean pendingCloseAfterKeyboardOpen = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getClass() == EmojiPopupViewActivity.class && getIntent().hasExtra("load")) {
            setContentView(R.layout.emoji_activity_layout_view);
            init();
        }
    }

    protected void init(){
        getSupportActionBar().setTitle(AXEmojiUtils.replaceWithEmojis(this,
                "AXEmojiView "+AXEmojiUtils.getEmojiUnicode(0x1f60d),20));

        layout = findViewById(R.id.layout);

        // get emoji edit text
        edtParent = findViewById(R.id.edt_parent);
        edt = findViewById(R.id.edt);
        emojiImg = findViewById(R.id.imageView);
        plusImg = findViewById(R.id.plusView);
        textView = findViewById(R.id.textview);

        AXEmojiPager emojiPager = UI.loadView(this,edt);
        AXEmojiPager plusPager = UI.loadView(this,edt);
        dualLayout = new DualEmojiPagerLayout(this, emojiPager, plusPager);
        dualLayout.setEditText(edt);

        // create emoji popup
        layout.initPopupView(dualLayout);
        bindSearch(emojiPager, DualEmojiPagerLayout.Panel.LEFT);
        bindSearch(plusPager, DualEmojiPagerLayout.Panel.RIGHT);

        layout.hideAndOpenKeyboard();
        edt.setOnClickListener(view -> {
            if (isPopupVisible()) {
                panelShowing = false;
                pendingCloseAfterKeyboardOpen = true;
                layout.openKeyboard();
            }
        });

        emojiImg.setOnClickListener(view -> onPanelButtonClicked(DualEmojiPagerLayout.Panel.LEFT));
        plusImg.setOnClickListener(view -> onPanelButtonClicked(DualEmojiPagerLayout.Panel.RIGHT));

        findViewById(R.id.send_emoji).setOnClickListener(view -> {
            if (!TextUtils.isEmpty(edt.getText())){
                textView.setText(edt.getText().toString());
                edt.setText("");
            }
        });

        layout.setPopupListener(new SimplePopupAdapter() {
            @Override
            public void onShow() {
                panelShowing = true;
                pendingCloseAfterKeyboardOpen = false;
            }

            @Override
            public void onDismiss() {
                if (!layout.isKeyboardOpen()) {
                    panelShowing = false;
                }
                pendingCloseAfterKeyboardOpen = false;
            }

            @Override
            public void onKeyboardOpened(int height) {
                pendingCloseAfterKeyboardOpen = false;
            }

            @Override
            public void onKeyboardClosed() {
                if (!panelShowing && layout.isShowing()) {
                    layout.hidePopupView();
                }
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (layout.isShowingSearchView()) {
            layout.hideSearchView();
            return;
        }
        if (panelShowing) {
            panelShowing = false;
            pendingCloseAfterKeyboardOpen = true;
            layout.openKeyboard();
            return;
        }
        super.onBackPressed();
    }

    private void onPanelButtonClicked(DualEmojiPagerLayout.Panel panel) {
        if (layout.isShowingSearchView()) {
            layout.hideSearchView();
            dualLayout.showPanel(panel);
            panelShowing = true;
            pendingCloseAfterKeyboardOpen = false;
            return;
        }

        if (panelShowing) {
            if (dualLayout.getActivePanel() == panel) {
                panelShowing = false;
                pendingCloseAfterKeyboardOpen = true;
                layout.openKeyboard();
            } else {
                dualLayout.showPanel(panel);
            }
        } else {
            dualLayout.showPanel(panel);
            panelShowing = true;
            pendingCloseAfterKeyboardOpen = false;
            layout.show();
        }
    }

    private void bindSearch(AXEmojiPager pager, DualEmojiPagerLayout.Panel panel) {
        if (AXEmojiManager.isAXEmojiView(pager.getPage(0))) {
            pager.setOnFooterItemClicked((view, leftIcon) -> {
                if (!leftIcon) {
                    return;
                }
                dualLayout.showPanel(panel);
                layout.setSearchView(new AXEmojiSearchView(this, pager.getPage(0)));
                layout.showSearchView();
            });
        }
    }

    private boolean isPopupVisible() {
        return panelShowing || layout.isShowingSearchView();
    }
}
