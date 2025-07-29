package org.wei.messagedistributionservice.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.wei.messagedistributionservice.dao.Channel;
import org.wei.messagedistributionservice.dao.ChannelRepository;
import org.wei.messagedistributionservice.dao.Group;
import org.wei.messagedistributionservice.dao.GroupRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
                           @RequestParam(value = "channelIds", required = false) String channelIds,
                           RedirectAttributes redirectAttributes) {
        // 如果是编辑已存在的group，先从数据库加载它以保持关联关系的完整性
        if (group.getId() != null) {
            Optional<Group> existingGroup = groupRepository.findById(group.getId());
            if (existingGroup.isPresent()) {
                Group managedGroup = existingGroup.get();
                // 更新基础属性
                managedGroup.setName(group.getName());
                managedGroup.setDescription(group.getDescription());
                managedGroup.setUpdatedAt(LocalDateTime.now());
                
                // 先清除现有的关联关系
                managedGroup.getChannels().clear();
                groupRepository.save(managedGroup); // 保存以清除关联关系
                
                // 处理新的channels关联
                handleChannelAssociations(channelIds, managedGroup);
                
                groupRepository.save(managedGroup);
            } else {
                // 如果找不到现有的group，则创建新的
                setupNewGroup(group);
                handleChannelAssociations(channelIds, group);
                groupRepository.save(group);
            }
        } else {
            // 创建新的group
            setupNewGroup(group);
            handleChannelAssociations(channelIds, group);
            groupRepository.save(group);
        }
        
        redirectAttributes.addFlashAttribute("message", "Group saved successfully!");
        return "redirect:/groups";
    }
    
    private void setupNewGroup(Group group) {
        group.setUpdatedAt(LocalDateTime.now());
        if (group.getCreatedAt() == null) {
            group.setCreatedAt(LocalDateTime.now());
        }
    }
    
    private void handleChannelAssociations(String channelIds, Group group) {
        // 处理channels关联
        if (channelIds != null && !channelIds.isEmpty()) {
            // 解析channelIds字符串为List<Long>
            List<Long> channelIdList = new ArrayList<>();
            String[] ids = channelIds.split(",");
            for (String id : ids) {
                try {
                    if (!id.trim().isEmpty()) {
                        channelIdList.add(Long.parseLong(id.trim()));
                    }
                } catch (NumberFormatException e) {
                    // 忽略无效的ID
                }
            }
            
            if (!channelIdList.isEmpty()) {
                List<Channel> channels = channelRepository.findAllById(channelIdList);
                Set<Channel> channelSet = new HashSet<>(channels);
                group.setChannels(channelSet);
            } else {
                group.setChannels(new HashSet<>());
            }
        } else {
            group.setChannels(new HashSet<>());
        }
    }

    @GetMapping("/delete/{id}")
    public String deleteGroup(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        groupRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("message", "Group deleted successfully!");
        return "redirect:/groups";
    }
}
