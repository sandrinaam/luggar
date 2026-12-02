package com.example.luggar.item;

import com.example.luggar.item.dto.ItemResponse;
import org.springframework.stereotype.Component;

@Component
public class ItemMapper {

    public ItemResponse toResponse(Item item){
        return new ItemResponse(
                item.getId(),
                item.getItemType()
        );
    }

}
