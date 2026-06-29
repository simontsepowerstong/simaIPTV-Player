package org.iptv.player;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.google.android.exoplayer2.ExoPlaybackException;
import com.google.android.exoplayer2.ExoPlayerFactory;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.SimpleExoPlayer;
import com.google.android.exoplayer2.source.MediaSource;
import com.google.android.exoplayer2.source.hls.HlsMediaSource;
import com.google.android.exoplayer2.trackselection.AdaptiveTrackSelection;
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector;
import com.google.android.exoplayer2.trackselection.TrackSelection;
import com.google.android.exoplayer2.ui.PlayerView;
import com.google.android.exoplayer2.upstream.DefaultBandwidthMeter;
import com.google.android.exoplayer2.upstream.DefaultHttpDataSourceFactory;
import com.google.android.exoplayer2.util.Util;

public class PlayerActivity extends Activity {

    private SimpleExoPlayer mPlayer;
    private PlayerView mPlayerView;
    private String mChannelName;
    private String mChannelUrl;
    private ProgressBar mLoading;
    private TextView mTitleView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        mChannelName = getIntent().getStringExtra("channel_name");
        mChannelUrl = getIntent().getStringExtra("channel_url");

        mPlayerView = findViewById(R.id.player_view);
        mLoading = findViewById(R.id.loading);
        mTitleView = findViewById(R.id.channel_title);
        mTitleView.setText(mChannelName);

        initializePlayer();
    }

    private void initializePlayer() {
        TrackSelection.Factory trackSelectionFactory = new AdaptiveTrackSelection.Factory();
        DefaultTrackSelector trackSelector = new DefaultTrackSelector(trackSelectionFactory);

        DefaultBandwidthMeter bandwidthMeter = new DefaultBandwidthMeter();
        DefaultHttpDataSourceFactory dataSourceFactory = new DefaultHttpDataSourceFactory(
            Util.getUserAgent(this, "IPTV-Player"),
            bandwidthMeter
        );

        mPlayer = ExoPlayerFactory.newSimpleInstance(this, trackSelector);
        mPlayer.setPlayWhenReady(true);

        mPlayer.addListener(new Player.DefaultEventListener() {
            @Override
            public void onPlayerStateChanged(boolean playWhenReady, int playbackState) {
                if (playbackState == Player.STATE_BUFFERING) {
                    mLoading.setVisibility(View.VISIBLE);
                } else {
                    mLoading.setVisibility(View.GONE);
                }
            }

            @Override
            public void onPlayerError(ExoPlaybackException error) {
                mLoading.setVisibility(View.GONE);
                mTitleView.setText(mChannelName + " - 加载失败");
            }
        });

        mPlayerView.setPlayer(mPlayer);

        MediaSource mediaSource = new HlsMediaSource(
            Uri.parse(mChannelUrl),
            dataSourceFactory,
            Handler::new,
            null
        );

        mPlayer.prepare(mediaSource);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_ESCAPE) {
            releasePlayer();
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onStop() {
        super.onStop();
        releasePlayer();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        releasePlayer();
    }

    private void releasePlayer() {
        if (mPlayer != null) {
            mPlayer.stop();
            mPlayer.release();
            mPlayer = null;
        }
    }
}
