package oas.dreyka.oascore.client.screen.widget.popup.entries;

/** What the layout of the list panel needs to know about its content. */
interface EntriesContent {
    int count();

    boolean full();

    int tailLines();

    int tailRoom();
}
