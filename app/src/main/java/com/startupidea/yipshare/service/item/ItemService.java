package com.startupidea.yipshare.service.item;

import com.startupidea.yipshare.database.repository.ItemRepository;
import com.startupidea.yipshare.dto.item.Item;
import com.startupidea.yipshare.dto.item.ItemAvailability;
import com.startupidea.yipshare.dto.item.ItemField;
import com.startupidea.yipshare.dto.item.ItemPayload;
import com.startupidea.yipshare.util.exception.InvalidItem;
import com.startupidea.yipshare.R;
import com.startupidea.yipshare.util.exception.ConflictException;
import com.startupidea.yipshare.util.exception.ResourceNotFound;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class ItemService {

    public static final int DESCRIPTION_MIN_LENGTH = 10;

    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public List<Item> getAllItems(String condominiumId, String query) {
        if (condominiumId == null) return new ArrayList<>();
        return itemRepository.getAllItemsByCondominiumId(condominiumId, query);
    }

    public List<Item> filterMyItems(List<Item> items, String userId) {
        List<Item> matches = new ArrayList<>();
        for (Item item : items) {
            if (item.isOwnedBy(userId)) matches.add(item);
        }
        return matches;
    }

    public List<Item> filterAvailableItems(List<Item> items, String userId) {
        List<Item> matches = new ArrayList<>();
        for (Item item : items) {
            if (!item.isOwnedBy(userId) && item.getAvailability() == ItemAvailability.AVAILABLE) matches.add(item);
        }
        return matches;
    }

    public void validate(ItemPayload payload) {
        Set<ItemField> invalidFields = EnumSet.noneOf(ItemField.class);

        if (payload.getName().trim().isEmpty()) invalidFields.add(ItemField.NAME);
        if (payload.getDescription().trim().length() < DESCRIPTION_MIN_LENGTH) invalidFields.add(ItemField.DESCRIPTION);
        if (payload.getImageUri() == null) invalidFields.add(ItemField.IMAGE);
        if (payload.getLoanDurations().isEmpty()) invalidFields.add(ItemField.LOAN_DURATIONS);

        if (!invalidFields.isEmpty()) throw new InvalidItem(invalidFields);
    }

    public Item createItem(String condominiumId, ItemPayload payload) {
        if (condominiumId == null) throw new ConflictException("User has no condominium to publish in", R.string.error_sin_condominio);
        validate(payload);
        return itemRepository.createItem(condominiumId, payload);
    }

    public Item modifyItem(String userId, Item item, ItemPayload payload) {
        ensureOwnerCanChange(userId, item);
        validate(payload);
        return itemRepository.modifyItem(item, payload);
    }

    public void deleteItem(String userId, Item item) {
        if (item.isOwnedBy(userId)) ensureOwnerCanChange(userId, item);
        itemRepository.deleteItem(item);
    }

    private void ensureOwnerCanChange(String userId, Item item) {
        if (item == null || !item.isOwnedBy(userId)) throw new ResourceNotFound("Item does not exist or belongs to another user", R.string.error_articulo_no_existe);
        if (item.getAvailability() != ItemAvailability.AVAILABLE) throw new ConflictException("Only an available item can be modified or deleted", R.string.error_articulo_no_disponible);
    }
}
