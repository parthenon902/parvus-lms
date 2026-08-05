package com.parvus.lms.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@DiscriminatorValue("ITEM")
public class MaterialElement extends ModuleElement {

//    @Enumerated(EnumType.STRING)
    @Column(name = "item_type") // LECTURE, PDF, LINK
    private String type;

    @Column(name = "content_path", columnDefinition = "TEXT")
    private String contentPath;

    @Column(name = "text_body", columnDefinition = "TEXT")
    private String textBody;

    public MaterialElement() {
    }
}
