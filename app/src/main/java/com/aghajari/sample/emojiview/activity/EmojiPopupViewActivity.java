package com.aghajari.sample.emojiview.activity;

import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.graphics.drawable.DrawableCompat;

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

public class EmojiPopupViewActivity extends AppCompatActivity {
    AXEmojiPopupLayout layout;

    FrameLayout edtParent;
    AXEmojiEditText edt;
    AppCompatImageView emojiImg;
    AXEmojiTextView textView;

    private boolean isShowing = false;
    // Keep this flag and the paired onKeyboardClosed() cleanup together.
    // When the user leaves emoji mode by reopening the IME, the popup must be
    // cleared only after the keyboard transition finishes. Moving that cleanup
    // earlier causes the input bar / keyboard to jump.
    private boolean resetToInitialStateOnKeyboardClose = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getIntent().hasExtra("load")) {
            setContentView(R.layout.emoji_activity_layout_view);
            init(Color.BLACK);
        }
    }

    protected void init(final int color){

        getSupportActionBar().setTitle(AXEmojiUtils.replaceWithEmojis(this,
                "AXEmojiView "+AXEmojiUtils.getEmojiUnicode(0x1f60d),20));

        layout = findViewById(R.id.layout);

        // get emoji edit text
        edtParent = findViewById(R.id.edt_parent);
        edt = findViewById(R.id.edt);
        emojiImg = findViewById(R.id.imageView);
        textView = findViewById(R.id.textview);

        AXEmojiPager emojiPager = UI.loadView(this,edt);

        // create emoji popup
        layout.initPopupView(emojiPager);

        // SearchView
        if (AXEmojiManager.isAXEmojiView(emojiPager.getPage(0))) {
            layout.setSearchView(new AXEmojiSearchView(this, emojiPager.getPage(0)));
            emojiPager.setOnFooterItemClicked((view, leftIcon) -> {
                if (leftIcon) layout.showSearchView();
            });
        }

        layout.hideAndOpenKeyboard();
        edt.setOnClickListener(view -> {
            if (layout.isShowing()) {
                resetToInitialStateOnKeyboardClose = true;
            }
            layout.openKeyboard();
        });

        emojiImg.setOnClickListener(view -> {
            if (isShowing){
                resetToInitialStateOnKeyboardClose = true;
                layout.openKeyboard();
            }else{
                resetToInitialStateOnKeyboardClose = false;
                layout.show();
            }
        });

        findViewById(R.id.send_emoji).setOnClickListener(view -> {
            if (!TextUtils.isEmpty(edt.getText())){
                textView.setText(edt.getText().toString());
                edt.setText("");
            }
        });

        layout.setPopupListener(new SimplePopupAdapter() {
            @Override
            public void onShow() {
                updateButton(true);
            }

            @Override
            public void onDismiss() {
                resetToInitialStateOnKeyboardClose = false;
                updateButton(false);
            }

            @Override
            public void onKeyboardOpened(int height) {
                // Do not hide the popup here. Doing so during the IME-open phase
                // causes the input area to jump because both transitions run at once.
                updateButton(false);
            }

            @Override
            public void onKeyboardClosed() {
                // Do not move this reset to onKeyboardOpened(). The popup can stay
                // visually hidden behind the IME while the keyboard is open; the
                // correct time to force it back to the initial state is when the IME
                // has fully closed.
                if (resetToInitialStateOnKeyboardClose) {
                    resetToInitialStateOnKeyboardClose = false;
                    if (layout.isShowing()) {
                        layout.hidePopupView();
                    }
                    updateButton(false);
                    return;
                }
                updateButton(layout.isShowing());
            }

            private void updateButton(boolean emoji){
                if (isShowing==emoji) return;
                isShowing = emoji;
                Drawable dr;
                if (emoji){
                    dr = AppCompatResources.getDrawable(EmojiPopupViewActivity.this, R.drawable.ic_msg_panel_kb);
                }else {
                    dr = AppCompatResources.getDrawable(EmojiPopupViewActivity.this, R.drawable.ic_msg_panel_smiles);
                }
                DrawableCompat.setTint(DrawableCompat.wrap(dr), color);
                emojiImg.setImageDrawable(dr);
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (!layout.onBackPressed())
            super.onBackPressed();
    }
}
