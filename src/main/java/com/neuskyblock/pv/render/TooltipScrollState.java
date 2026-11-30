package com.neuskyblock.pv.render;

public final class TooltipScrollState {
    private String lastKey = "";
    private int offset = 0;
    private int maxScroll = 0;

    public void updateHoverKey(String key) {
        String safe = key == null ? "" : key;
        if (!safe.equals(lastKey)) {
            lastKey = safe;
            offset = 0;
            maxScroll = 0;
        }
    }

    public void setMaxScroll(int maxScroll) {
        this.maxScroll = Math.max(0, maxScroll);
        if (offset > this.maxScroll) {
            offset = this.maxScroll;
        }
    }

    public boolean consumeScroll(double scrollY) {
        if (maxScroll <= 0) {
            return false;
        }
        int delta = scrollY > 0 ? -2 : 2;
        offset = Math.clamp(offset + delta, 0, maxScroll);
        return true;
    }

    public int getOffset() {
        return offset;
    }
}
