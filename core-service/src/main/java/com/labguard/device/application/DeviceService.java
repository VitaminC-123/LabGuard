package com.labguard.device.application;

import com.labguard.device.domain.Device;
import com.labguard.device.domain.DeviceRepository;
import com.labguard.device.domain.DeviceType;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DeviceService {
    private final DeviceRepository devices;

    public DeviceService(DeviceRepository devices) {
        this.devices = devices;
    }

    public List<Device> list() {
        return devices.findAll();
    }

    /** 返回令牌；令牌只在此时可见。 */
    public String register(Long roomId, String code, DeviceType type) {
        // 设备编号会出现在 MQTT 主题中，因此只允许安全字符
        if (roomId == null || type == null || code == null || !code.matches("[A-Za-z0-9_-]{1,50}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        String token = TokenGenerator.newToken();
        try {
            devices.add(roomId, code, type.name(), TokenGenerator.hash(token));
        } catch (DataIntegrityViolationException e) {
            // 编号重复或房间不存在
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        return token;
    }

    public void update(Long id, Long roomId, DeviceType type) {
        if (roomId == null || type == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        try {
            requireFound(devices.update(id, roomId, type.name()));
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    public String resetToken(Long id) {
        String token = TokenGenerator.newToken();
        requireFound(devices.updateToken(id, TokenGenerator.hash(token)));
        return token;
    }

    public void delete(Long id) {
        requireFound(devices.delete(id));
    }

    private void requireFound(int rows) {
        if (rows == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}
