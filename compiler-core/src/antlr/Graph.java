package antlr;

import org.antlr.v4.runtime.misc.MultiMap;
import org.antlr.v4.runtime.misc.OrderedHashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class Graph {
    private final Set<String> nodes = new OrderedHashSet<String>();
    private final Map<String,String> funcRetType = new HashMap<>();
    private final MultiMap<String,String> edges = new MultiMap<>();
    public void addNode(String node){
        nodes.add(node);
    }
    public void addNode(String node, String retType){
        nodes.add(node);
        funcRetType.put(node, retType);
    }
    public void addEdge(String caller,String callee){
        edges.map(caller,callee);
    }

    public String toDot() {
        StringBuilder buf = new StringBuilder();
        buf.append("digraph G {\n")
                .append(" ranksep = 0.25;\n")
                .append(" edge [arrowsize = 0.5]\n");

        for(String node : nodes){
            String type = funcRetType.getOrDefault(node,"unknown");
            String color;
            switch (type){
                case "int":
                    color="#87CEFA";
                    break;
                case "double":
                    color="#98FB98";
                    break;
                case "void":
                    color="#FFD700";
                    break;
                default:
                    color="#dddddd";
            }
            buf.append(String.format("  \"%s\" [shape=circle, style=filled, fillcolor=\"%s\", fontname=\"ArialNarrow\"];\n",node,color));
        }

        buf.append("\n");
        edges.getPairs().forEach(edge ->
                buf.append(" ")
                        .append(edge.a)
                        .append(" -> ")
                        .append(edge.b)
                        .append(";\n"));
        buf.append("}\n");
        return buf.toString();
    }
}
