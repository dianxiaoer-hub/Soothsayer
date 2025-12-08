package com.example.zhouyi.ui.fragment;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.fragment.app.Fragment;
import com.beihang.zhouyi.R;
import com.beihang.zhouyi.model.tarot.TarotCard;
import com.beihang.zhouyi.model.tarot.TarotModel;

/**
 * 塔罗抽牌 fragment（匹配PRD“3D翻转动画”要求）
 */
public class TarotFlipFragment extends Fragment {
    private ImageView ivTarotCard;
    private TarotModel tarotModel;
    private OnCardFlipListener listener;

    public interface OnCardFlipListener {
        void onFlipFinish(TarotCard card);
    }

    public void setOnCardFlipListener(OnCardFlipListener listener) {
        this.listener = listener;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tarot_flip, container, false);
        ivTarotCard = view.findViewById(R.id.iv_tarot_card);
        tarotModel = new TarotModel(getContext());

        // 点击卡片触发抽牌动画
        ivTarotCard.setOnClickListener(v -> startFlipAnimation());
        return view;
    }

    /**
     * 3D翻转动画（PRD视觉效果要求）
     */
    private void startFlipAnimation() {
        // 1. 背面翻到正面（Y轴旋转180°）
        ObjectAnimator flipToFront = ObjectAnimator.ofFloat(ivTarotCard, "rotationY", 0f, 180f);
        flipToFront.setDuration(800);
        flipToFront.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());

        flipToFront.addListener(new android.animation.Animator.AnimatorListener() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                // 2. 生成随机塔罗牌（离线从SQLite获取）
                TarotCard randomCard = tarotModel.getRandomTarotCard();
                // 3. 切换卡片正面图片
                ivTarotCard.setImageResource(getCardResId(randomCard.getId()));
                // 4. 回调结果
                if (listener != null) {
                    listener.onFlipFinish(randomCard);
                }
            }

            @Override public void onAnimationStart(android.animation.Animator animation) {}
            @Override public void onAnimationCancel(android.animation.Animator animation) {}
            @Override public void onAnimationRepeat(android.animation.Animator animation) {}
        });

        flipToFront.start();
    }

    /**
     * 根据塔罗牌ID获取图片资源
     */
    private int getCardResId(String cardId) {
        // 示例：cardId对应drawable中的塔罗牌图片
        switch (cardId) {
            case "01": return R.drawable.tarot_01_magician;
            case "02": return R.drawable.tarot_02_high_priestess;
            // 其他牌对应关系...
            default: return R.drawable.tarot_back;
        }
    }
}
