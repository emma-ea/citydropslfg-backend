/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.oddlycodes.service;

import com.oddlycodes.entity.CityDrop;
import com.oddlycodes.entity.CityDropChat;
import com.oddlycodes.exception.AppException;
import com.oddlycodes.model.ChatRequest;
import com.oddlycodes.utils.EntityUtils;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

/**
 *
 * @author root
 */
@Stateless
public class ChatService {

    @Inject
    private DatabaseService dbService;

    @Inject
    private CityDropService cityDropService;

    @Inject
    private EntityUtils entityUtils;

    public CityDropChat postChat(ChatRequest data, String actor) {
        if (StringUtils.isBlank(data.chat())) {
            throw new AppException("Chat comment cannot be empty");
        }

        CityDrop drop = cityDropService.findDrop(data.dropMentioned());

        CityDropChat chat = new CityDropChat();
        chat.setComment(data.chat());
        chat.setCityDrop(drop);

        entityUtils.idGenerator(chat, actor);
        dbService.getEm().persist(chat);
        return chat;
    }

    public List<CityDropChat> fetchChats(String dropId) {
        return dbService.getEm()
                .createQuery(
                        "SELECT c FROM CityDropChat c "
                        + "WHERE c.cityDrop.id = :dropId "
                        + "AND (c.deleted = FALSE OR c.deleted IS NULL) "
                        + "ORDER BY c.createdAt ASC",
                        CityDropChat.class)
                .setParameter("dropId", dropId)
                .getResultList();
    }

}
