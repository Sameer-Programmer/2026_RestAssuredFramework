
package api.payload;

import api.pojo.Pet;

public class PetPayloadBuilder {

    public static Pet createPetPayload(
            String categoryName,
            String petName,
            String photoUrl,
            String tagName,
            String status) {

        Pet pet = new Pet();

        // Create Category object
        Pet.Category category = new Pet.Category();
        category.setName(categoryName);
        pet.setCategory(category);

        // Set Pet name
        pet.setName(petName);

        // Add Photo URL
        pet.getPhotoUrls().add(photoUrl);

        // Create Tag object
        Pet.Tag tag = new Pet.Tag();
        tag.setName(tagName);
        pet.getTags().add(tag);

        // Set Pet status
        pet.setStatus(status);

        return pet;
    }
}
