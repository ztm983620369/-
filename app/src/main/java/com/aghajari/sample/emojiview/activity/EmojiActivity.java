package com.aghajari.sample.emojiview.activity;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;

import android.text.TextUtils;
import android.widget.FrameLayout;
import android.view.inputmethod.InputMethodManager;

import com.aghajari.emojiview.AXEmojiManager;
import com.aghajari.emojiview.search.AXEmojiSearchView;
import com.aghajari.emojiview.view.AXEmojiPopup;

import com.aghajari.emojiview.AXEmojiUtils;
import com.aghajari.emojiview.view.AXEmojiEditText;
import com.aghajari.emojiview.view.AXEmojiPager;
import com.aghajari.emojiview.view.AXEmojiTextView;
import com.aghajari.sample.emojiview.R;
import com.aghajari.sample.emojiview.UI;
import com.aghajari.sample.emojiview.customs.DualEmojiPagerLayout;

public class EmojiActivity extends AppCompatActivity {
    FrameLayout edtParent;
    AXEmojiEditText edt;
    AppCompatImageView emojiImg;
    AppCompatImageView plusImg;
    AXEmojiTextView textView;
    private AXEmojiPopup popup;
    private DualEmojiPagerLayout dualLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.emoji_activity_layout);


        getSupportActionBar().setTitle(AXEmojiUtils.replaceWithEmojis(this,
                "AXEmojiView "+AXEmojiUtils.getEmojiUnicode(0x1f60d),20));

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
        popup = new AXEmojiPopup(dualLayout);

        edt.setOnClickListener(view -> {
            if (popup.isShowingSearchView()) {
                popup.hideSearchView();
                showKeyboard();
                return;
            }
            if (popup.isShowing()) {
                popup.dismiss();
                showKeyboard();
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

        bindSearch(emojiPager, DualEmojiPagerLayout.Panel.LEFT);
        bindSearch(plusPager, DualEmojiPagerLayout.Panel.RIGHT);
    }

    private void onPanelButtonClicked(DualEmojiPagerLayout.Panel panel) {
        if (popup.isShowingSearchView()) {
            popup.hideSearchView();
            dualLayout.showPanel(panel);
            return;
        }

        if (popup.isShowing()) {
            if (dualLayout.getActivePanel() == panel) {
                popup.dismiss();
                showKeyboard();
            } else {
                dualLayout.showPanel(panel);
            }
        } else {
            dualLayout.showPanel(panel);
            popup.show();
        }
    }

    private void bindSearch(AXEmojiPager pager, DualEmojiPagerLayout.Panel panel) {
        if (AXEmojiManager.isAXEmojiView(pager.getPage(0))) {
            pager.setOnFooterItemClicked((view, leftIcon) -> {
                if (!leftIcon) {
                    return;
                }
                dualLayout.showPanel(panel);
                popup.setSearchView(new AXEmojiSearchView(this, pager.getPage(0)));
                popup.showSearchView();
            });
        }
    }

    private void showKeyboard() {
        edt.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(edt, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    @Override
    public void onBackPressed() {
        if (popup != null && popup.onBackPressed()) {
            return;
        }
        super.onBackPressed();
    }
}
