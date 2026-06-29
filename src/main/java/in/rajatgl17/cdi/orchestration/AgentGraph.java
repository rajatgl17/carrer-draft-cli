package in.rajatgl17.cdi.orchestration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AgentGraph {

    private final Map<String, AgentNode> nodes;

    public AgentGraph(List<AgentNode> nodeList) {
        this.nodes = nodeList.stream()
                .collect(Collectors.toMap(AgentNode::nodeId, Function.identity()));
        log.info("AgentGraph initialized with nodes: {}", nodes.keySet());
    }

    public String run(String startNodeId, InterviewContext ctx) {
        String current = startNodeId;
        int steps = 0;
        int maxSteps = 20;

        while (current != null) {
            if (steps++ > maxSteps) {
                log.error("AgentGraph exceeded max steps — possible cycle. Aborting at node: {}", current);
                break;
            }

            AgentNode node = nodes.get(current);
            if (node == null) {
                log.error("No node registered with id: '{}'. Known nodes: {}", current, nodes.keySet());
                break;
            }

            log.debug("Executing node: {}", current);
            NodeResult result = node.process(ctx);

            if (result.responseFragment() != null) {
                ctx.addFragment(result.responseFragment());
            }
            current = result.nextNode();
        }

        return ctx.buildResponse();
    }
}
