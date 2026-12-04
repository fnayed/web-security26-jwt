package chnu.edu.websecurity26.service;

import chnu.edu.websecurity26.model.AuditNote;
import chnu.edu.websecurity26.model.Item;
import chnu.edu.websecurity26.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;

    public List<Item> findAll() {
        return itemRepository.findAll();
    }

    public List<AuditNote> auditNotes() {
        return itemRepository.findAll().stream().map(AuditNote::of).toList();
    }

    public AuditNote auditNote(Long id) {
        return AuditNote.of(findById(id));
    }

    public Item findById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Item not found: " + id));
    }

    @PreAuthorize("hasAuthority('item:write')")
    public Item create(Item item) {
        item.setId(null);
        return itemRepository.save(item);
    }

    @PreAuthorize("hasAuthority('item:write')")
    public Item update(Long id, Item source) {
        Item item = findById(id);
        item.setName(source.getName());
        item.setDescription(source.getDescription());
        return itemRepository.save(item);
    }

    @PreAuthorize("hasAuthority('item:delete')")
    public void delete(Long id) {
        itemRepository.delete(findById(id));
    }
}
