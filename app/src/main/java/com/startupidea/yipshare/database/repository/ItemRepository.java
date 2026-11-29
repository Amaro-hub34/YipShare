package com.startupidea.yipshare.database.repository;

import com.startupidea.yipshare.dto.item.Item;
import com.startupidea.yipshare.dto.item.ItemPayload;
import java.util.List;

public interface ItemRepository {

    List<Item> getAllItemsByCondominiumId(String condominiumId, String query);

    Item createItem(String condominiumId, ItemPayload payload);

    Item modifyItem(Item item, ItemPayload payload);

    void deleteItem(Item item);
}
