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

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/channels")
public class ChannelController {
    
    private final ChannelRepository channelRepository;
    
    public ChannelController(ChannelRepository channelRepository) {
        this.channelRepository = channelRepository;
    }
    
    @GetMapping
    public String listChannels(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("id"));
        Page<Channel> channelPage = channelRepository.findAll(pageable);
        
        model.addAttribute("channels", channelPage);
        return "channels";
    }
    
    @GetMapping("/new")
    public String newChannelForm(Model model) {
        model.addAttribute("channel", new Channel());
        model.addAttribute("authTypes", Channel.AuthType.values());
        
        // 传递默认内容映射
        Map<String, String> defaultContents = new HashMap<>();
        for (Channel.AuthType authType : Channel.AuthType.values()) {
            defaultContents.put(authType.name(), authType.getDefaultContent());
        }
        model.addAttribute("defaultContents", defaultContents);
        
        return "channel_form";
    }
    
    @GetMapping("/edit/{id}")
    public String editChannelForm(@PathVariable Long id, Model model) {
        Optional<Channel> channel = channelRepository.findById(id);
        if (channel.isPresent()) {
            model.addAttribute("channel", channel.get());
            model.addAttribute("authTypes", Channel.AuthType.values());
            
            // 传递默认内容映射
            Map<String, String> defaultContents = new HashMap<>();
            for (Channel.AuthType authType : Channel.AuthType.values()) {
                defaultContents.put(authType.name(), authType.getDefaultContent());
            }
            model.addAttribute("defaultContents", defaultContents);
            
            return "channel_form";
        } else {
            return "redirect:/channels";
        }
    }
    
    @PostMapping("/save")
    public String saveChannel(@ModelAttribute Channel channel, RedirectAttributes redirectAttributes) {
        // 验证JSON格式
        if (channel.getAuthContent() != null && !channel.getAuthContent().trim().isEmpty()) {
            if (!channel.isAuthContentValidJson()) {
                redirectAttributes.addFlashAttribute("message", "Invalid JSON format in Authentication Content!");
                redirectAttributes.addFlashAttribute("messageType", "error");
                // 重定向回表单页面并保留用户输入
                if (channel.getId() != null) {
                    // 编辑页面
                    redirectAttributes.addFlashAttribute("channel", channel);
                    return "redirect:/channels/edit/" + channel.getId();
                } else {
                    // 新建页面
                    redirectAttributes.addFlashAttribute("channel", channel);
                    return "redirect:/channels/new";
                }
            }
        }
        
        channel.setUpdatedAt(LocalDateTime.now());
        if (channel.getCreatedAt() == null) {
            channel.setCreatedAt(LocalDateTime.now());
        }
        
        channelRepository.save(channel);
        redirectAttributes.addFlashAttribute("message", "Channel saved successfully!");
        redirectAttributes.addFlashAttribute("messageType", "success");
        return "redirect:/channels";
    }
    
    @GetMapping("/delete/{id}")
    public String deleteChannel(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        channelRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("message", "Channel deleted successfully!");
        redirectAttributes.addFlashAttribute("messageType", "success");
        return "redirect:/channels";
    }
}