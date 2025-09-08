package vikaash;

import java.util.*;

//===== User =====
class User {
    private int id;
    private String name;
    private String email;
    private String role;

    public User(int id, String name, String email, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public String getName() { return name; }
    public String getRole() { return role; }
}

//===== Channel =====
class Channel {
    protected int channelId;
    protected String name;
    protected int rateLimit;
    protected String status;

    public Channel(int channelId, String name, int rateLimit) {
        this.channelId = channelId;
        this.name = name;
        this.rateLimit = rateLimit;
        this.status = "Active";
    }

    public String getName() { return name; }

    public boolean validate(Post post) {
        return post != null && !post.getContent().isEmpty();
    }

    public void publish(Post post) {
        if (validate(post)) {
            post.setStatus("Published");
            System.out.println("Published on " + name + ": " + post);
        } else {
            post.setStatus("Failed");
            System.out.println("Failed to publish on " + name);
        }
    }
}

//===== Inheritance (TwitterChannel / LinkedInChannel) =====
class TwitterChannel extends Channel {
    public TwitterChannel(int id) {
        super(id, "Twitter", 5);
    }

    @Override
    public boolean validate(Post post) {
        // Twitter-specific validation: max length 280
        return post != null && post.getContent().length() <= 280;
    }
}

class LinkedInChannel extends Channel {
    public LinkedInChannel(int id) {
        super(id, "LinkedIn", 10);
    }
}

//===== Post =====
class Post {
    private int postId;
    private String content;
    private String status;
    private Channel channel;

    public Post(int postId, String content, Channel channel) {
        this.postId = postId;
        this.content = content;
        this.channel = channel;
        this.status = "Draft";
    }

    public void setStatus(String status) { this.status = status; }
    public String getStatus() { return status; }
    public Channel getChannel() { return channel; }
    public String getContent() { return content; }

    @Override
    public String toString() {
        return "Post#" + postId + " [" + channel.getName() + "] " + status + " - " + content;
    }
}

//===== Scheduler Service =====
class SchedulerService {
    private List<Post> posts = new ArrayList<>();

    // Overloading: schedule now
    public void schedule(Post post) {
        post.setStatus("Scheduled");
        posts.add(post);
    }

    // Overloading: schedule with time
    public void schedule(Post post, String time) {
        post.setStatus("Scheduled for " + time);
        posts.add(post);
    }

    public void publishAll() {
        for (Post p : posts) {
            p.getChannel().publish(p); // polymorphism
        }
    }

    public void listByChannel(String channelName) {
        for (Post p : posts) {
            if (p.getChannel().getName().equals(channelName)) {
                System.out.println(p);
            }
        }
    }
}

//===== Main App =====
public class SchedulerAppMain {
    public static void main(String[] args) {
        User u1 = new User(1, "Pradeep", "p@example.com", "Admin");

        Channel twitter = new TwitterChannel(101);
        Channel linkedin = new LinkedInChannel(102);

        Post p1 = new Post(1, "Hello Twitter!", twitter);
        Post p2 = new Post(2, "Hello LinkedIn!", linkedin);

        SchedulerService scheduler = new SchedulerService();
        scheduler.schedule(p1);
        scheduler.schedule(p2);

        System.out.println("=== Scheduled Posts ===");
        scheduler.listByChannel("Twitter");
        scheduler.listByChannel("LinkedIn");

        System.out.println("\n=== Publishing ===");
        scheduler.publishAll();
    }
}