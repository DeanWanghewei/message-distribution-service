package org.wei.messagedistributionservice.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.wei.messagedistributionservice.Channel;
import org.wei.messagedistributionservice.ChannelRepository;
import org.wei.messagedistributionservice.Group;
import org.wei.messagedistributionservice.GroupRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Controller
@RequestMapping("/groups")
public class GroupController {

    private final GroupRepository groupRepository;
    private final ChannelRepository channelRepository;

    public GroupController(GroupRepository groupRepository, ChannelRepository channelRepository) {
        this.groupRepository = groupRepository;
        this.channelRepository = channelRepository;
    }

    @GetMapping
    public String listGroups(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        Page<Group> groupPage = groupRepository.findAllWithChannels(pageable);

        model.addAttribute("groups", groupPage);
        return "groups";
    }

    @GetMapping("/new")
    public String newGroupForm(Model model) {
        model.addAttribute("group", new Group());
        
        // 获取所有channels用于选择
        List<Channel> channels = StreamSupport.stream(channelRepository.findAll().spliterator(), false)
                .collect(Collectors.toList());
        model.addAttribute("allChannels", channels);
        
        return "group_form";
    }

    @GetMapping("/edit/{id}")
    public String editGroupForm(@PathVariable Long id, Model model) {
        Optional<Group> group = groupRepository.findById(id);
        if (group.isPresent()) {
            model.addAttribute("group", group.get());
            
            // 获取所有channels用于选择
            List<Channel> channels = StreamSupport.stream(channelRepository.findAll().spliterator(), false)
                    .collect(Collectors.toList());
            model.addAttribute("allChannels", channels);
            
            return "group_form";
        } else {
            return "redirect:/groups";
        }
    }

    @PostMapping("/save")
    public String saveGroup(@ModelAttribute Group group, 
                           @RequestParam(value = "channelIds", required = false) List<Long> channelIds,
                           RedirectAttributes redirectAttributes) {
        group.setUpdatedAt(LocalDateTime.now());
        if (group.getCreatedAt() == null) {
            group.setCreatedAt(LocalDateTime.now());
        }

        // 处理channels关联
        if (channelIds != null && !channelIds.isEmpty()) {
            List<Channel> channels = channelRepository.findAllById(channelIds);
            Set<Channel> channelSet = new HashSet<>(channels);
            group.setChannels(channelSet);
            
            // 确保双向关联
            for (Channel channel : channelSet) {
                channel.getGroups().add(group);
            }
        } else {
            group.setChannels(new HashSet<>());
        }

        groupRepository.save(group);
        redirectAttributes.addFlashAttribute("message", "Group saved successfully!");
        return "redirect:/groups";
    }

    @GetMapping("/delete/{id}")
    public String deleteGroup(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        groupRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("message", "Group deleted successfully!");
        return "redirect:/groups";
    }
}