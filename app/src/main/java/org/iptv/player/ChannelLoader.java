package org.iptv.player;

import android.content.Context;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChannelLoader {

    private Context mContext;
    private static final Pattern EXTINF_PATTERN =
        Pattern.compile("#EXTINF:(\\d+)(?:\\s+([^,]*))?,(.+)");
    private static final Pattern TVG_ID_PATTERN =
        Pattern.compile("tvg-id=\"([^\"]*)\"");
    private static final Pattern TVG_LOGO_PATTERN =
        Pattern.compile("tvg-logo=\"([^\"]*)\"");
    private static final Pattern GROUP_PATTERN =
        Pattern.compile("group-title=\"([^\"]*)\"");

    public ChannelLoader(Context context) {
        this.mContext = context;
    }

    public List<ChannelGroup> load() {
        Map<String, List<Channel>> groups = new LinkedHashMap<>();

        try (InputStream is = mContext.getResources().openRawResource(R.raw.channels);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {

            String line;
            String currentName = null;
            String currentLogo = null;
            String currentGroup = null;
            String currentTvgId = null;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.startsWith("#EXTM3U")) {
                    continue;
                }

                if (line.startsWith("#EXTINF:")) {
                    Matcher m = EXTINF_PATTERN.matcher(line);
                    if (m.find()) {
                        String attrs = m.group(2);
                        currentName = m.group(3);

                        if (attrs != null) {
                            Matcher tvg = TVG_ID_PATTERN.matcher(attrs);
                            currentTvgId = tvg.find() ? tvg.group(1) : "";

                            Matcher logo = TVG_LOGO_PATTERN.matcher(attrs);
                            currentLogo = logo.find() ? logo.group(1) : "";

                            Matcher grp = GROUP_PATTERN.matcher(attrs);
                            currentGroup = grp.find() ? grp.group(1) : "未分类";
                        }
                    }
                    continue;
                }

                // URL line
                if (!line.startsWith("#") && line.length() > 0 && currentName != null) {
                    String url = line;
                    String group = currentGroup != null ? currentGroup : "未分类";
                    String name = currentName;
                    String logo = currentLogo != null ? currentLogo : "";
                    String tvgId = currentTvgId != null ? currentTvgId : "";

                    Channel channel = new Channel(name, url, logo, group, tvgId);

                    if (!groups.containsKey(group)) {
                        groups.put(group, new ArrayList<Channel>());
                    }
                    groups.get(group).add(channel);

                    // Reset
                    currentName = null;
                    currentLogo = null;
                    currentGroup = null;
                    currentTvgId = null;
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        List<ChannelGroup> result = new ArrayList<>();
        for (Map.Entry<String, List<Channel>> entry : groups.entrySet()) {
            result.add(new ChannelGroup(entry.getKey(), entry.getValue()));
        }
        return result;
    }
}
