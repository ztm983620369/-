package com.aghajari.sample.emojiview.customs;

import android.content.Context;
import android.widget.EditText;

import com.aghajari.emojiview.view.AXEmojiLayout;
import com.aghajari.emojiview.view.AXEmojiPager;
import com.aghajari.emojiview.view.AXPopupInterface;

public class DualEmojiPagerLayout extends AXEmojiLayout {

    public enum Panel {
        LEFT,
        RIGHT
    }

    private final AXEmojiPager leftPager;
    private final AXEmojiPager rightPager;
    private Panel activePanel = Panel.LEFT;

    public DualEmojiPagerLayout(Context context, AXEmojiPager leftPager, AXEmojiPager rightPager) {
        super(context);
        this.leftPager = leftPager;
        this.rightPager = rightPager;

        EditText editText = leftPager.getEditText() != null ? leftPager.getEditText() : rightPager.getEditText();
        if (editText != null) {
            setEditText(editText);
        }

        initPager(this.leftPager);
        initPager(this.rightPager);
        showPanel(Panel.LEFT);
    }

    private void initPager(AXEmojiPager pager) {
        pager.show();
        addView(pager, new AXEmojiLayout.LayoutParams());
    }

    public void showPanel(Panel panel) {
        activePanel = panel;
        leftPager.setVisibility(panel == Panel.LEFT ? VISIBLE : GONE);
        rightPager.setVisibility(panel == Panel.RIGHT ? VISIBLE : GONE);
        getActivePager().bringToFront();
    }

    public Panel getActivePanel() {
        return activePanel;
    }

    public AXEmojiPager getActivePager() {
        return activePanel == Panel.LEFT ? leftPager : rightPager;
    }

    public AXEmojiPager getLeftPager() {
        return leftPager;
    }

    public AXEmojiPager getRightPager() {
        return rightPager;
    }

    @Override
    public void setEditText(EditText editText) {
        super.setEditText(editText);
        leftPager.setEditText(editText);
        rightPager.setEditText(editText);
    }

    @Override
    public void setPopupInterface(AXPopupInterface popupInterface) {
        super.setPopupInterface(popupInterface);
        leftPager.setPopupInterface(popupInterface);
        rightPager.setPopupInterface(popupInterface);
    }

    @Override
    public void dismiss() {
        super.dismiss();
        leftPager.dismiss();
        rightPager.dismiss();
    }
}
