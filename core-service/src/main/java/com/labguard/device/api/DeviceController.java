package com.labguard.device.api;

import com.labguard.device.application.DeviceService;
import com.labguard.device.domain.Device;
import com.labguard.device.domain.DeviceType;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {
    private final DeviceService service;

    public DeviceController(DeviceService service) {
        this.service = service;
    }

    record NewDevice(Long roomId, String code, DeviceType type) {}
    record DeviceChange(Long roomId, DeviceType type) {}

    @GetMapping
    public List<Device> list() {
        return service.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> register(@RequestBody NewDevice d) {
        return Map.of("code", d.code() == null ? "" : d.code(),
                      "token", service.register(d.roomId(), d.code(), d.type()));
    }

    @PutMapping("/{id}")
    public void update(@PathVariable("id") Long id, @RequestBody DeviceChange d) {
        service.update(id, d.roomId(), d.type());
    }

    @PostMapping("/{id}/token")
    public Map<String, String> resetToken(@PathVariable("id") Long id) {
        return Map.of("token", service.resetToken(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        service.delete(id);
    }
}
