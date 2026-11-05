package pl.zpo.muzeum.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pl.zpo.muzeum.dto.ExhibitRequest;
import pl.zpo.muzeum.dto.ExhibitResponse;
import pl.zpo.muzeum.model.ExhibitCategory;
import pl.zpo.muzeum.service.ExhibitService;

@RestController
@RequestMapping("/api/exhibits")
public class ExhibitController {

    private final ExhibitService exhibitService;

    public ExhibitController(ExhibitService exhibitService) {
        this.exhibitService = exhibitService;
    }

    /** GET /api/exhibits albo GET /api/exhibits?roomId=1 */
    @GetMapping
    public List<ExhibitResponse> getAll(@RequestParam(required = false) Long roomId) {
        return exhibitService.findAll(roomId);
    }

    @GetMapping("/{id}")
    public ExhibitResponse getById(@PathVariable Long id) {
        return exhibitService.findById(id);
    }

    /** Lista kategorii do selecta w formularzu. */
    @GetMapping("/categories")
    public ExhibitCategory[] getCategories() {
        return ExhibitCategory.values();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExhibitResponse create(@Valid @RequestBody ExhibitRequest request) {
        return exhibitService.create(request);
    }

    @PutMapping("/{id}")
    public ExhibitResponse update(@PathVariable Long id, @Valid @RequestBody ExhibitRequest request) {
        return exhibitService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        exhibitService.delete(id);
    }
}
