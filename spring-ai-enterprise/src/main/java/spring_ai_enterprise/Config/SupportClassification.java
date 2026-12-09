package spring_ai_enterprise.Config;

public record SupportClassification(
    String category,
    String priority,
    String summary,
    String recommendedAction
){

}
