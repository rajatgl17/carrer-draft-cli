package in.rajatgl17.cdi.orchestration;

public record NodeResult(
        String nextNode,          // null = terminal (END)
        String responseFragment   // null = this node produces no output text
) {
    public static NodeResult terminal(String fragment) {
        return new NodeResult(null, fragment);
    }

    public static NodeResult next(String nextNode) {
        return new NodeResult(nextNode, null);
    }

    public static NodeResult nextWithFragment(String nextNode, String fragment) {
        return new NodeResult(nextNode, fragment);
    }
}
