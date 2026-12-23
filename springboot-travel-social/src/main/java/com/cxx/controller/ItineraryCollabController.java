package com.cxx.controller;

import com.cxx.entity.ItineraryCollabMessage;
import com.cxx.entity.R;
import com.cxx.service.ItineraryCollabService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 行程协作 Controller
 */
@Slf4j
@RestController
@RequestMapping("/itinerary/collab")
@RequiredArgsConstructor
@Api(tags = "行程协作服务")
public class ItineraryCollabController {

    private final ItineraryCollabService collabService;

    /**
     * 创建协作房间
     * POST /itinerary/collab/create
     */
    @PostMapping("/create")
    @ApiOperation("创建协作房间")
    public R createRoom(@RequestBody Map<String, Object> body) {
        try {
            Object creatorRaw = body.get("creatorId") != null ? body.get("creatorId") : body.get("userId");
            if (creatorRaw == null) {
                return R.error("创建人不能为空");
            }
            Long creatorId   = Long.valueOf(String.valueOf(creatorRaw));
            String title     = (String) body.get("title");
            String destination = (String) body.get("destination");
            Integer days     = body.get("days") != null
                    ? Integer.valueOf(String.valueOf(body.get("days"))) : 3;
            Map<String, Object> data = collabService.createRoom(creatorId, title, destination, days);
            return R.success(data);
        } catch (Exception e) {
            log.error("createRoom failed", e);
            return R.error(e.getMessage());
        }
    }

    /**
     * 通过邀请码加入协作房间
     * POST /itinerary/collab/join/{code}
     */
    @PostMapping("/join/{code}")
    @ApiOperation("通过邀请码加入协作房间")
    public R joinRoom(
            @ApiParam("邀请码") @PathVariable("code") String code,
            @RequestBody Map<String, Object> body) {
        try {
            Long userId = Long.valueOf(String.valueOf(body.get("userId")));
            Map<String, Object> data = collabService.joinRoom(code, userId);
            return R.success(data);
        } catch (Exception e) {
            log.error("joinRoom failed, code={}", code, e);
            return R.error(e.getMessage());
        }
    }

    /**
     * 获取房间详情
     * GET /itinerary/collab/room/{roomId}
     */
    @GetMapping("/room/{roomId}")
    @ApiOperation("获取房间详情")
    public R getRoomDetail(@ApiParam("房间ID") @PathVariable("roomId") Long roomId) {
        try {
            Map<String, Object> room = collabService.getRoomDetail(roomId);
            return R.success(room);
        } catch (Exception e) {
            log.error("getRoomDetail failed, roomId={}", roomId, e);
            return R.error(e.getMessage());
        }
    }

    /**
     * 获取房间成员列表
     * GET /itinerary/collab/members/{roomId}
     */
    @GetMapping("/members/{roomId}")
    @ApiOperation("获取房间成员列表")
    public R getMembers(@ApiParam("房间ID") @PathVariable("roomId") Long roomId) {
        try {
            List<Map<String, Object>> members = collabService.getMembers(roomId);
            return R.success(members);
        } catch (Exception e) {
            log.error("getMembers failed, roomId={}", roomId, e);
            return R.error(e.getMessage());
        }
    }

    /**
     * 发送协作消息
     * POST /itinerary/collab/{roomId}/message
     */
    @PostMapping("/{roomId}/message")
    @ApiOperation("发送协作消息")
    public R sendMessage(
            @ApiParam("房间ID") @PathVariable("roomId") Long roomId,
            @RequestBody Map<String, Object> body) {
        try {
            Long userId  = Long.valueOf(String.valueOf(body.get("userId")));
            String content = (String) body.get("content");
            ItineraryCollabMessage msg = collabService.sendMessage(roomId, userId, content);
            return R.success(msg);
        } catch (Exception e) {
            log.error("sendMessage failed, roomId={}", roomId, e);
            return R.error(e.getMessage());
        }
    }

    /**
     * 协作房间向 AI 发问
     * POST /itinerary/collab/{roomId}/ask
     */
    @PostMapping("/{roomId}/ask")
    @ApiOperation("协作房间向AI发问")
    public R askAi(
            @ApiParam("房间ID") @PathVariable("roomId") Long roomId,
            @RequestBody Map<String, Object> body) {
        try {
            Long userId = Long.valueOf(String.valueOf(body.get("userId")));
            String content = (String) body.get("content");
            ItineraryCollabMessage aiMsg = collabService.askAi(roomId, userId, content);
            return R.success(aiMsg);
        } catch (Exception e) {
            log.error("askAi failed, roomId={}", roomId, e);
            return R.error(e.getMessage());
        }
    }

    /**
     * 触发 AI 综合生成行程（仅 owner）
     * POST /itinerary/collab/{roomId}/generate
     */
    @PostMapping("/{roomId}/generate")
    @ApiOperation("触发AI综合生成行程（仅owner可调用）")
    public R generateItinerary(
            @ApiParam("房间ID") @PathVariable("roomId") Long roomId,
            @RequestBody Map<String, Object> body) {
        try {
            Long userId = Long.valueOf(String.valueOf(body.get("userId")));
            Map<String, Object> data = collabService.generateItinerary(roomId, userId);
            return R.success(data);
        } catch (Exception e) {
            log.error("generateItinerary failed, roomId={}", roomId, e);
            return R.error(e.getMessage());
        }
    }

    /**
     * 获取房间历史消息
     * GET /itinerary/collab/{roomId}/messages
     */
    @GetMapping("/{roomId}/messages")
    @ApiOperation("获取房间历史消息")
    public R getMessages(@ApiParam("房间ID") @PathVariable("roomId") Long roomId) {
        try {
            List<ItineraryCollabMessage> msgs = collabService.getMessages(roomId);
            return R.success(msgs);
        } catch (Exception e) {
            log.error("getMessages failed, roomId={}", roomId, e);
            return R.error(e.getMessage());
        }
    }
}
