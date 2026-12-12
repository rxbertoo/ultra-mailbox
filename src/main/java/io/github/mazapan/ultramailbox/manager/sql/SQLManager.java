package io.github.mazapan.ultramailbox.manager.sql;

import io.github.mazapan.ultramailbox.UltraMailBox;
import io.github.mazapan.ultramailbox.mailbox.MailBox;
import io.github.mazapan.ultramailbox.mailbox.messages.MailMsg;
import io.github.mazapan.ultramailbox.mailbox.stand.MailStand;
import io.github.mazapan.ultramailbox.utils.libs.KatsuUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;

import java.sql.*;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

public class SQLManager {

    private final UltraMailBox plugin;

    private Connection connection;
    private Statement statement;

    public SQLManager(UltraMailBox plugin) {
        this.plugin = plugin;
    }

    /**
     * Connect to the database.
     */
    public void connect() {
        FileConfiguration config = plugin.getConfig();
        try {


            if (config.getBoolean("config.database.enable")) {
                String host = config.getString("config.database.host");
                String port = config.getString("config.database.port");

                String username = config.getString("config.database.username");
                String password = config.getString("config.database.password");
                String database = config.getString("config.database.database");

                connection = DriverManager.getConnection("jdbc:mysql://" + host + ":" + port + "/" + database, username, password);
                plugin.getLogger().info("Success Connected to MySQL!");
            } else {
                connection = DriverManager.getConnection("jdbc:sqlite:" + plugin.getDataFolder() + "/database.db");
                plugin.getLogger().info("Success Connected to SQLite!");
            }
            this.setup();
        } catch (SQLException e) {
            plugin.getLogger().warning("Failed to connect to database!");
            e.printStackTrace();
        }
    }

    /**
     * Set up the database.
     */
    private void setup() throws SQLException {
        this.createTable();
        this.insertData();
    }

    /**
     * Disconnect from the database.
     */
    public void disconnect() {
        try {
            // Remove all mailbox armor-stands.

            this.deleteRows();
            this.saveData();

            // Close sql connection.
            connection.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Load the mailbox data from the database.
     */
    public void insertData() throws SQLException {
        PreparedStatement statement = connection.prepareStatement("SELECT * FROM mailbox");
        ResultSet resultSet = statement.executeQuery();

        while (resultSet.next()) {
            String playerUUID = resultSet.getString("playerUUID");

            // Get data from database, and convert base64 to object
            String mailData = new String(Base64.getDecoder().decode(resultSet.getString("mailData")));
            String mailMsgData = new String(Base64.getDecoder().decode(resultSet.getString("mailMsgData")));
            String mailItemsData = new String(Base64.getDecoder().decode(resultSet.getString("mailItemsData")));

            MailBox mailBox = new MailBox(UUID.randomUUID());
            /*
             * Insert mail data at database.
             */
            if (!mailData.equalsIgnoreCase("")) {
                String[] s = mailData.split(";");

                for (int i = 0; i < s.length; i++) {
                    String[] mailDataSplitSplit = s[i].split(":");
                    String[] locationSplit = mailDataSplitSplit[0].split(",");

                    String name = mailDataSplitSplit[1];
                    UUID mailStandUUID = UUID.fromString(mailDataSplitSplit[2]);

                    Location location = new Location(Bukkit.getServer().getWorld(locationSplit[0]), Double.parseDouble(locationSplit[1]), Double.parseDouble(locationSplit[2]), Double.parseDouble(locationSplit[3]), Float.parseFloat(locationSplit[4]), Float.parseFloat(locationSplit[5]));
                    MailStand mailStand = new MailStand(plugin, name, mailStandUUID, UUID.fromString(playerUUID), location);

                    mailBox.getMailStands().add(mailStand);
                }
            }


            /*
             * Insert mail message data at database.
             */
            if (!mailMsgData.equalsIgnoreCase("")) {
                String[] a = mailMsgData.split(";");

                for (int i = 0; i < a.length; i++) {
                    String author = a[i].split(",-,")[0];
                    String date = a[i].split(",-,")[1];
                    boolean read = Boolean.parseBoolean(a[i].split(",-,")[2]);
                    String[] pages = a[i].split(",-,")[3].split(",");

                    ItemStack book = new ItemStack(Material.WRITTEN_BOOK);
                    BookMeta bookMeta = (BookMeta) book.getItemMeta();

                    bookMeta.setTitle("Blank");
                    bookMeta.setAuthor(author);

                    for (String page : pages) {
                        bookMeta.addPage(page);
                    }

                    book.setItemMeta(bookMeta);
                    mailBox.getMailMsg().add(new MailMsg(book, date, author, read));
                }
            }

            if (!mailItemsData.equalsIgnoreCase("")) {
                String[] a = mailItemsData.split(";");

                for (int i = 0; i < a.length; i++) {

                    String author = a[i].split(",")[0];
                    String date = a[i].split(",")[1];

                    ItemStack itemStack = KatsuUtils.deserialize(a[i].split(",")[2]);
                    mailBox.getMailMsg().add(new MailMsg(itemStack, date, author, false, false));
                }
            }
            plugin.getMailBoxMap().put(UUID.fromString(playerUUID), mailBox);
        }
        resultSet.close();
        statement.close();
    }

    /**
     * Create the tables if they don't exist.
     */
    public void saveData() throws SQLException {
        PreparedStatement preparedStatement = connection.prepareStatement("INSERT INTO mailbox (playerUUID, mailMsgData, mailData, mailItemsData) VALUES (?, ?, ?, ?)");

        for (UUID playerUUID : plugin.getMailBoxMap().keySet()) {

            MailBox mailBox = plugin.getMailBoxMap().get(playerUUID);
            preparedStatement.setString(1, playerUUID.toString());

            /*
             * Save mailbox letters data.
             */
            List<String> mailMsgData = new ArrayList<>();
            List<String> mailMsgItems = new ArrayList<>();

            if (!mailBox.getMailMsg().isEmpty()) {
                mailBox.getMailMsg().forEach(mailMsg -> {
                    if (mailMsg.isBook())
                        mailMsgData.add(mailMsg.toMailString());
                    else
                        mailMsgItems.add(mailMsg.toItemString());
                });

                preparedStatement.setString(2, Base64.getEncoder().encodeToString(String.join(";", mailMsgData).getBytes()));
                preparedStatement.setString(4, Base64.getEncoder().encodeToString(String.join(";", mailMsgItems).getBytes()));

            } else {
                preparedStatement.setString(2, "");
                preparedStatement.setString(4, "");
            }

            /*
             * Save mailbox stands data.
             */
            List<String> mailData = new ArrayList<>();

            if (!mailBox.getMailStands().isEmpty()) {
                mailBox.getMailStands().forEach(mailStand -> mailData.add(mailStand.toString()));
                preparedStatement.setString(3, Base64.getEncoder().encodeToString(String.join(";", mailData).getBytes()));

            } else {
                preparedStatement.setString(3, "");

            }
            preparedStatement.execute();
        }
    }


    private void createTable() throws SQLException {
        String table = "CREATE TABLE IF NOT EXISTS mailbox (playerUUID TEXT, mailMsgData TEXT, mailData TEXT, mailItemsData TEXT)";
        statement = connection.createStatement();
        statement.execute(table);
    }

    private void deleteRows() throws SQLException {
        statement = connection.createStatement();
        statement.executeUpdate("DELETE FROM mailbox");
    }
}
