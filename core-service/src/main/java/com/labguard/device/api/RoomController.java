package com.labguard.device.api;

import com.labguard.device.application.RoomService;
import com.labguard.device.domain.Room;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {
    private final RoomService service;

    public RoomController(RoomService service) {
        this.service = service;
    }

    record RoomRequest(String name, String location) {}

    @GetMapping
    public List<Room> list() {
        return service.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@RequestBody RoomRequest r) {
        service.create(r.name(), r.location());
    }

    @PutMapping("/{id}")
    public void update(@PathVariable("id") Long id, @RequestBody RoomRequest r) {
        service.update(id, r.name(), r.location());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        service.delete(id);
    }
}
