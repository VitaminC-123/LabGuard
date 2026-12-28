package com.labguard.device.application;

import com.labguard.device.domain.Room;
import com.labguard.device.domain.RoomRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RoomService {
    private final RoomRepository rooms;

    public RoomService(RoomRepository rooms) {
        this.rooms = rooms;
    }

    public List<Room> list() {
        return rooms.findAll();
    }

    public void create(String name, String location) {
        requireName(name);
        try {
            rooms.add(name, location);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    public void update(Long id, String name, String location) {
        requireName(name);
        try {
            if (rooms.update(id, name, location) == 0) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    public void delete(Long id) {
        try {
            if (rooms.delete(id) == 0) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }
        } catch (DataIntegrityViolationException e) {
            // Phong con thiet bi thi khong cho xoa
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
    }

    private void requireName(String name) {
        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }
}
