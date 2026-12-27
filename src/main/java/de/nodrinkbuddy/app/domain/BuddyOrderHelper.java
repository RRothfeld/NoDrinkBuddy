package de.nodrinkbuddy.app.domain;

import de.nodrinkbuddy.app.data.Models;

import java.util.ArrayList;
import java.util.List;

public final class BuddyOrderHelper {
    private BuddyOrderHelper() {}

    /**
     * Swaps a buddy from fromIndex to toIndex and normalizes sortOrder to 0..n-1.
     */
    public static List<Models.Buddy> move(List<Models.Buddy> buddies, int fromIndex, int toIndex) {
        if (fromIndex < 0 || fromIndex >= buddies.size()
                || toIndex < 0 || toIndex >= buddies.size()
                || fromIndex == toIndex) {
            return buddies;
        }
        List<Models.Buddy> mutable = new ArrayList<>(buddies);
        Models.Buddy item = mutable.remove(fromIndex);
        mutable.add(toIndex, item);

        List<Models.Buddy> normalized = new ArrayList<>(mutable.size());
        for (int i = 0; i < mutable.size(); i++) {
            normalized.add(mutable.get(i).withSortOrder(i));
        }
        return normalized;
    }
}
