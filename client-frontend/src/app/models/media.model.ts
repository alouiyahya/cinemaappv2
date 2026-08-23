/**
 * Media interface — represents a media resource (image/video/document) from the backend.
 * Maps to com.aflami.model.Media entity.
 * The backend field is 'media' (String URL), and typeMedia is an enum: IMAGE, VIDEO, DOCUMENT.
 * The film reference is @JsonIgnore on the backend Media entity to avoid circular refs,
 * but Spring Data REST may expose it via the /api/medias endpoint.
 */
export interface Media {
  id: number;
  media: string;
  typeMedia: 'IMAGE' | 'VIDEO' | 'DOCUMENT';
  addedDate?: string;
  film?: { id: number };
}
