package org.iptv.player;

import android.view.ViewGroup;
import androidx.leanback.widget.ImageCardView;
import androidx.leanback.widget.Presenter;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

public class CardPresenter extends Presenter {

    private static class ViewHolder extends Presenter.ViewHolder {
        private ImageCardView mCardView;
        public ViewHolder(ViewGroup parent) {
            super(new ImageCardView(parent.getContext()));
            mCardView = (ImageCardView) view;
            mCardView.setInfoVisibility(ImageCardView.CARD_INFO_VISIBLE_ALWAYS);
        }
        public ImageCardView getCardView() { return mCardView; }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent) {
        return new ViewHolder(parent);
    }

    @Override
    public void onBindViewHolder(Presenter.ViewHolder viewHolder, Object item) {
        Channel ch = (Channel) item;
        ViewHolder vh = (ViewHolder) viewHolder;
        vh.getCardView().setTitleText(ch.getName());
        vh.getCardView().setContentText(ch.getGroup());

        if (ch.getLogo() != null && !ch.getLogo().isEmpty()) {
            Glide.with(vh.getCardView().getContext())
                .load(ch.getLogo())
                .apply(new RequestOptions()
                    .placeholder(android.R.color.darker_gray)
                    .error(android.R.color.darker_gray)
                    .override(200, 200))
                .into(vh.getCardView().getMainImageView());
        } else {
            vh.getCardView().setMainImage(null);
        }
    }

    @Override
    public void onUnbindViewHolder(Presenter.ViewHolder viewHolder) {
        ViewHolder vh = (ViewHolder) viewHolder;
        vh.getCardView().setTitleText(null);
        vh.getCardView().setContentText(null);
    }
}
