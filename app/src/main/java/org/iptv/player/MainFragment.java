package org.iptv.player;

import android.content.Intent;
import android.os.Bundle;
import androidx.leanback.app.BrowseSupportFragment;
import androidx.leanback.widget.ArrayObjectAdapter;
import androidx.leanback.widget.HeaderItem;
import androidx.leanback.widget.ListRow;
import androidx.leanback.widget.ListRowPresenter;
import androidx.leanback.widget.OnItemViewClickedListener;
import androidx.leanback.widget.Presenter;
import androidx.leanback.widget.Row;
import androidx.leanback.widget.RowPresenter;
import java.util.List;

public class MainFragment extends BrowseSupportFragment {

    private ArrayObjectAdapter mRowsAdapter;

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        setupUI();
        loadChannels();
    }

    private void setupUI() {
        setTitle(getString(R.string.app_name));
        setHeadersState(HEADERS_ENABLED);
        setBrandColor(getResources().getColor(R.color.primary));
        setBadgeDrawable(getResources().getDrawable(R.drawable.icon, null));

        mRowsAdapter = new ArrayObjectAdapter(new ListRowPresenter());
        setAdapter(mRowsAdapter);

        setOnItemViewClickedListener(new OnItemViewClickedListener() {
            @Override
            public void onItemClicked(Presenter.ViewHolder itemViewHolder,
                                       Object item,
                                       RowPresenter.ViewHolder rowViewHolder,
                                       Row row) {
                if (item instanceof Channel) {
                    Channel ch = (Channel) item;
                    Intent intent = new Intent(getActivity(), PlayerActivity.class);
                    intent.putExtra("channel_name", ch.getName());
                    intent.putExtra("channel_url", ch.getUrl());
                    intent.putExtra("channel_logo", ch.getLogo());
                    startActivity(intent);
                }
            }
        });
    }

    private void loadChannels() {
        ChannelLoader loader = new ChannelLoader(getActivity());
        List<ChannelGroup> groups = loader.load();

        for (ChannelGroup group : groups) {
            HeaderItem header = new HeaderItem(group.getName().hashCode(), group.getName());
            ArrayObjectAdapter cardAdapter = new ArrayObjectAdapter(new CardPresenter());
            for (Channel ch : group.getChannels()) {
                cardAdapter.add(ch);
            }
            mRowsAdapter.add(new ListRow(header, cardAdapter));
        }
    }
}
