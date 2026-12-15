package kg.helicopterflight.model;

public class FaqItem extends Localized {

    private Long id;
    private int sortOrder;

    public String getQuestion() { return text("question"); }
    public String getAnswer() { return text("answer"); }

    @Override
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}
