package org.wei.messagedistributionservice.dao;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.HashSet;

@Entity
@Table(name = "channels")
public class Channel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "auth_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private AuthType type;

    @Column(name = "auth_content", length = 1000)
    private String authContent;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "channel_group",
        joinColumns = @JoinColumn(name = "channel_id"),
        inverseJoinColumns = @JoinColumn(name = "group_id")
    )
    private Set<Group> groups = new HashSet<>();

    // Constructors
    public Channel() {}

    public Channel(String name, AuthType type, String authContent) {
        this.name = name;
        this.type = type;
        this.authContent = authContent;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.groups = new HashSet<>();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AuthType getType() {
        return type;
    }

    public void setType(AuthType type) {
        this.type = type;
    }

    public String getAuthContent() {
        return authContent;
    }

    public void setAuthContent(String authContent) {
        this.authContent = authContent;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Set<Group> getGroups() {
        return groups;
    }

    public void setGroups(Set<Group> groups) {
        this.groups = groups;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // 验证authContent是否为有效的JSON（仅在需要时使用）
    public boolean isAuthContentValidJson() {
        if (this.authContent == null || this.authContent.trim().isEmpty()) {
            return true; // 空内容视为有效
        }

        try {
            com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
            objectMapper.readTree(this.authContent);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public enum AuthType {
        WECHAT_WORK("{\n  \"key\": \"wechat_key\"\n}"), // 企业微信
        WECHAT_WORK_BOT("{\n  \"webhook\": \"your_wechat_work_bot_webhook_url\"\n}"), // 企业微信机器人
        BARK("{\n  \"url\": \"your_bark_url\",\n  \"key\": \"your_bark_key\"\n}"); // Bark

        private final String defaultContent;

        AuthType(String defaultContent) {
            this.defaultContent = defaultContent;
        }

        public String getDefaultContent() {
            return defaultContent;
        }
    }
}