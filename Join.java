package cory.giveaways;
import java.util.regex.*;
/** Turns a Twitch IRC line into an entry. */
public record Join(String user, String name) {
    private static final Pattern LINE = Pattern.compile("^(?:@\\S+ )?:(\\w+)!\\S+ PRIVMSG #\\w+ :!join(?: +(\\w{1,16}))?(?:\\s.*)?$", Pattern.CASE_INSENSITIVE);
    public static Join parse(String line) {
        Matcher m = LINE.matcher(line);
        if (!m.matches()) return null;
        String user = m.group(1);
        String name = m.group(2) != null ? m.group(2) : user.substring(0, Math.min(16, user.length()));
        return new Join(user.toLowerCase(), name);
    }
}
