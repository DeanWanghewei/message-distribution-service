package org.wei.messagedistributionservice.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.wei.messagedistributionservice.dao.ChannelRepository;
import org.wei.messagedistributionservice.dao.GroupRepository;
import org.wei.messagedistributionservice.repository.MessageRepository;
import org.wei.messagedistributionservice.dao.Message;
import org.wei.messagedistributionservice.dao.Group;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class PageController {

    private final ChannelRepository channelRepository;
    private final GroupRepository groupRepository;
    private final MessageRepository messageRepository;

    public PageController(ChannelRepository channelRepository, GroupRepository groupRepository, MessageRepository messageRepository) {
        this.channelRepository = channelRepository;
        this.groupRepository = groupRepository;
        this.messageRepository = messageRepository;
    }

    @GetMapping("/")
    public String home() {
        return "public"; // 返回 public.html (位于 templates/)
    }

    @GetMapping("/public")
    public String publicPage() {
        return "public"; // 返回 public.html
    }

    @GetMapping("/login")
    public String login() {
        return "login"; // 返回 login.html
    }

    @GetMapping("/home")
    public String securedHome(Model model) {
        long channelCount = channelRepository.count();
        long groupCount = groupRepository.count();

        model.addAttribute("channelCount", channelCount);
        model.addAttribute("groupCount", groupCount);

        return "home"; // 返回 home.html (需要登录)
    }
    
    @GetMapping("/messages")
    public String messages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String groupKey,
            Model model) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Message> messagePage;
        
        if (groupKey != null && !groupKey.isEmpty()) {
            messagePage = messageRepository.findByGroupKeyOrderByCreatedAtDesc(groupKey, pageable);
        } else {
            messagePage = messageRepository.findAllByOrderByCreatedAtDesc(pageable);
        }
        
        // 获取所有相关的Group信息
        List<String> groupKeys = messagePage.getContent().stream()
                .map(Message::getGroupKey)
                .distinct()
                .collect(Collectors.toList());
        
        Map<String, Group> groupMap = groupRepository.findByGroupKeyIn(groupKeys)
                .stream()
                .collect(Collectors.toMap(Group::getGroupKey, g -> g));
        
        // 为每个Message设置Group信息
        List<Message> messagesWithGroups = messagePage.getContent().stream()
                .map(message -> {
                    Group group = groupMap.get(message.getGroupKey());
                    if (group != null) {
                        message.setGroup(group);
                    } else {
                        // 如果找不到对应的Group，创建一个仅包含name的虚拟Group
                        Group unknownGroup = new Group();
                        unknownGroup.setName("Unknown Group (" + message.getGroupKey() + ")");
                        message.setGroup(unknownGroup);
                    }
                    return message;
                })
                .collect(Collectors.toList());
        
        // 创建新的Page对象，包含设置好Group信息的Message列表
        Page<Message> messagePageWithGroups = new PageImpl<>(
                messagesWithGroups,
                messagePage.getPageable(),
                messagePage.getTotalElements()
        );
        
        List<String> allGroupKeys = messageRepository.findDistinctGroupKeys();
        
        model.addAttribute("messages", messagePageWithGroups);
        model.addAttribute("groupKeys", allGroupKeys);
        model.addAttribute("currentPage", page);
        model.addAttribute("currentGroupKey", groupKey);
        
        return "messages";
    }

    // Spring Security 默认处理 /login 和 /logout。你不需要显式定义它们，
    // 除非你想自定义登录处理逻辑或登录页视图名称。
}