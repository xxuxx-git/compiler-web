package antlr;

public class CallGraphListener extends CymbolSimpleBaseListener {
    String curFuctionName = null;
    public Graph graph = new Graph();

    @Override
    public void enterFuncDef(CymbolSimpleParser.FuncDefContext ctx) {
        super.enterFuncDef(ctx);
        String name=ctx.ID().getText();
        curFuctionName=name;
        graph.addNode(name,ctx.retType().getText());
    }

    @Override
    public void exitFuncDef(CymbolSimpleParser.FuncDefContext ctx) {
        super.exitFuncDef(ctx);
        curFuctionName=null;
    }

    @Override
    public void enterCallStat(CymbolSimpleParser.CallStatContext ctx) {
        super.enterCallStat(ctx);
        String name=ctx.ID().getText();
        if(curFuctionName!=null){
            graph.addEdge(curFuctionName,name);
        }
    }

    @Override
    public void enterCallExpr(CymbolSimpleParser.CallExprContext ctx) {
        super.enterCallExpr(ctx);
        String callee=ctx.ID().getText();
        if(curFuctionName!=null){
            graph.addEdge(curFuctionName,callee);
        }
    }
}
