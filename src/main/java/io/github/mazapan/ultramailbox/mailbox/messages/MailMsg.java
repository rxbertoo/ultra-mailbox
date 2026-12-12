package io.github.mazapan.ultramailbox.mailbox.messages;

import io.github.mazapan.ultramailbox.utils.libs.KatsuUtils;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;


public class MailMsg {

    private final ItemStack itemStack;
    private String date;

    private String author;

    private boolean read;
    private boolean book;

    public MailMsg(ItemStack itemStack) {
        this.itemStack = itemStack;
        this.read = false;
        this.book = true;
    }

    public MailMsg(ItemStack itemStack, String date, String author, boolean read) {
        this.itemStack = itemStack;
        this.date = date;
        this.author = author;
        this.read = read;
        this.book = true;
    }

    public MailMsg(ItemStack itemStack, String date, String author, boolean read, boolean book) {
        this.itemStack = itemStack;
        this.date = date;
        this.author = author;
        this.read = read;
        this.book = book;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public boolean isRead() {
        return read;
    }

    public boolean isBook() {
        return book;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public void setBook(boolean book) {
        this.book = book;
    }

    public String toMailString() {
        BookMeta meta = (BookMeta) itemStack.getItemMeta();
        return author + ",-," + date + ",-," + read + ",-," + String.join(",", meta.getPages());
    }

    public String toItemString() {
        return author + "," + date + "," + KatsuUtils.serialize(itemStack);
    }
}
