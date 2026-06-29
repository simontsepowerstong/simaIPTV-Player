package org.iptv.player;

import java.util.List;

public class Channel {
    private String name;
    private String url;
    private String logo;
    private String group;
    private String tvgId;

    public Channel(String name, String url, String logo, String group, String tvgId) {
        this.name = name;
        this.url = url;
        this.logo = logo;
        this.group = group;
        this.tvgId = tvgId;
    }

    public String getName() { return name; }
    public String getUrl() { return url; }
    public String getLogo() { return logo; }
    public String getGroup() { return group; }
    public String getTvgId() { return tvgId; }
}

class ChannelGroup {
    private String name;
    private List<Channel> channels;

    public ChannelGroup(String name, List<Channel> channels) {
        this.name = name;
        this.channels = channels;
    }

    public String getName() { return name; }
    public List<Channel> getChannels() { return channels; }
}
