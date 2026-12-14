package com.bustracking;

import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class BusController {
    private static final int MAX_BUS_NUMBER_LENGTH = 20;

    private final JdbcTemplate db;

    public BusController(JdbcTemplate db) {
        this.db = db;
    }

    public record RouteResponse(int id, String name) {}

    public record BusResponse(
        int id,
        String number,
        int routeId,
        String route,
        int currentStop,
        String updatedAt,
        List<String> stops
    ) {}

    public record NewBus(String number, Integer routeId) {}

    @GetMapping("/routes")
    public List<RouteResponse> routes() {
        return db.query("SELECT id, name FROM routes ORDER BY name",
            (rs, rowNum) -> new RouteResponse(rs.getInt("id"), rs.getString("name")));
    }

    @GetMapping("/buses")
    public List<BusResponse> buses(@RequestParam(defaultValue = "") String q) {
        String like = "%" + q.trim() + "%";
        List<BusResponse> buses = db.query("""
            SELECT b.id, b.number, b.route_id AS routeId, r.name AS route,
                   b.current_stop AS currentStop,
                   DATE_FORMAT(b.updated_at, '%h:%i %p') AS updatedAt
            FROM buses b JOIN routes r ON r.id = b.route_id
            WHERE b.number LIKE ? OR r.name LIKE ?
               OR EXISTS (SELECT 1 FROM stops s WHERE s.route_id = r.id AND s.name LIKE ?)
            ORDER BY b.number
            """, (rs, rowNum) -> new BusResponse(
                rs.getInt("id"),
                rs.getString("number"),
                rs.getInt("routeId"),
                rs.getString("route"),
                rs.getInt("currentStop"),
                rs.getString("updatedAt"),
                List.of()
            ), like, like, like);
        return buses.stream()
            .map(bus -> new BusResponse(
                bus.id(),
                bus.number(),
                bus.routeId(),
                bus.route(),
                bus.currentStop(),
                bus.updatedAt(),
                db.queryForList(
                    "SELECT name FROM stops WHERE route_id = ? ORDER BY seq",
                    String.class,
                    bus.routeId()
                )
            ))
            .toList();
    }

    @PostMapping("/buses")
    @ResponseStatus(HttpStatus.CREATED)
    public void add(@RequestBody NewBus bus) {
        if (bus == null || bus.number() == null || bus.number().isBlank()
            || bus.number().trim().length() > MAX_BUS_NUMBER_LENGTH
            || bus.routeId() == null || bus.routeId() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A bus number and valid route are required");
        }
        Integer routeExists = db.queryForObject(
            "SELECT COUNT(*) FROM routes WHERE id = ?", Integer.class, bus.routeId());
        if (routeExists == null || routeExists == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The selected route does not exist");
        }
        Integer stopCount = db.queryForObject(
            "SELECT COUNT(*) FROM stops WHERE route_id = ?", Integer.class, bus.routeId());
        if (stopCount == null || stopCount == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The selected route has no stops");
        }
        try {
            db.update("INSERT INTO buses (number, route_id) VALUES (?, ?)", bus.number().trim(), bus.routeId());
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A bus with that number already exists");
        }
    }

    @PostMapping("/buses/{id}/next")
    @Transactional
    public void next(@PathVariable int id) {
        Integer routeId = db.query("SELECT route_id FROM buses WHERE id = ?",
            rs -> rs.next() ? rs.getInt("route_id") : null, id);
        if (routeId == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bus not found");
        }
        Integer stopCount = db.queryForObject(
            "SELECT COUNT(*) FROM stops WHERE route_id = ?", Integer.class, routeId);
        if (stopCount == null || stopCount == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The bus route has no stops");
        }
        if (db.update("UPDATE buses SET current_stop = MOD(current_stop + 1, ?) WHERE id = ?", stopCount, id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bus not found");
        }
    }

    @DeleteMapping("/buses/{id}")
    public void delete(@PathVariable int id) {
        if (db.update("DELETE FROM buses WHERE id = ?", id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Bus not found");
        }
    }
}
