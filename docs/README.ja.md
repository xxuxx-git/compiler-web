<h1 align="center">CymbolSimple · オンラインコンパイラ</h1>

<p align="center"><strong>ブラウザで C 言語に似たプログラムを書き、LLVM IR や RISC-V アセンブリに変換される過程を追えます。</strong></p>

<p align="center"><a href="../README.md">简体中文</a> · <a href="README.en.md">English</a> · 日本語</p>

<p align="center">
  <a href="../LICENSE"><img src="license-mit.svg" alt="MIT License"></a>
  <img src="toolchain.svg" alt="Java 21 · ANTLR 4.13.2 · LLVM 13 · RISC-V">
</p>

<p align="center">
  <a href="#起動方法">起動方法</a> ·
  <a href="#機能一覧">機能一覧</a> ·
  <a href="#分岐を追う">分岐を追う</a> ·
  <a href="#コマンドライン">コマンドライン</a> ·
  <a href="#http-api">HTTP API</a>
</p>

## 基本操作

- **コンパイルする**　[9 つのサンプル](../examples/)から選ぶか、コードを直接入力して <kbd>Ctrl</kbd> + <kbd>Enter</kbd> を押します。
- **エラーを探す**　「诊断」のメッセージをクリックすると、該当箇所に移動します。[セミコロンが抜けた例](../examples/08-error-syntax.txt)で、`9` の後に `;` を追加してみてください。
- **結果を比較する**　ソースコードを見ながら右側のタブを切り替えます。ファイルは個別に、または「下载全部产物」から ZIP 形式でまとめて保存できます。

画面と診断メッセージは中国語です。FastAPI がサーバー上の Java コンパイラにソースコードを渡します。生成したプログラムは実行しません。

## 機能一覧

| 画面のタブ | 確認できる内容 |
| :--- | :--- |
| 诊断 | エラーや警告が発生した処理段階、行と列、メッセージ。 |
| Token | トークンの種類、文字列、位置、チャンネル。コメントは隠しチャンネルに入ります。 |
| 语法树 | 括弧や演算子の優先順位によって変わる構文木の階層。 |
| 语义 | 文法規則に伴う処理のログ、シンボルのスコープ、宣言位置、変数の値。 |
| LLVM IR | 算術演算、メモリアクセス、関数呼び出し、分岐に対応する中間表現。 |
| 控制流图 CFG | 関数ごとの基本ブロックと分岐。DOT と SVG で保存できます。 |
| 调用图 | 関数間の呼び出し関係。 |
| RISC-V 汇编 | アセンブリファイル `out.s` とオブジェクトファイル `out.o`。 |

## 起動方法

Git、Docker、Docker Compose を用意し、Linux x86-64 コンテナを使います。初回ビルドにはインターネット接続が必要です。

```bash
git clone https://github.com/xxuxx-git/compiler-web.git
cd compiler-web
docker compose up -d --build
docker compose ps
```

状態が `healthy` になったら、[エディタ](http://127.0.0.1:8000/)を開きます。既定ではホストのすべてのネットワークインターフェースでポートが公開されます。ポート番号やコンパイルの制限を変更する場合は、起動前に [`.env.example`](../.env.example) を `.env` にコピーして編集します。停止するには `docker compose down` を実行します。

## 分岐を追う

[サンプル⑥](../examples/06-if.txt)をコンパイルし、「控制流图 CFG」で関数 `pick` を選びます。入口のブロックから出る 2 本の矢印は、条件式 `if (a - b)` に対応します。

![関数 pick のソースコードと、真偽による分岐を示す制御フローグラフ](compiler-cfg.png)

「LLVM IR」に切り替えて、入口のブロックの末尾にある 3 命令を見てみましょう。

```llvm
%subtmp = sub i32 %av, %bv
%ifcond = icmp ne i32 %subtmp, 0
br i1 %ifcond, label %then, label %else
```

`sub` で差を求め、`icmp ne` で差がゼロかどうかを判定し、`br` で分岐します。値が異なれば **T** の経路で `a` を返し、同じなら **F** の経路で `b` を返します。「调用图」に切り替えると、`main` が `pick` を呼び出す関係を確認できます。

## 言語仕様

[文法定義](../compiler-core/src/CymbolSimple.g4)では、戻り値が `int` または `void` の関数、整数の引数、ローカル変数、四則演算、関数呼び出し、ブロック、`if/else`、`return` を扱えます。ループ、配列、浮動小数点数には未対応です。グローバル変数の宣言からは IR を生成しません。未宣言の変数に代入すると、警告を出して暗黙に `int` 型の変数を宣言します。

## コマンドライン

Linux x86-64 または Windows x86-64 の Git Bash で JDK 21 と curl を用意します。リポジトリのルートから [Java コンパイラ](../compiler-core/src/antlr/CompileCli.java)を単独で実行できます。

```bash
bash scripts/fetch-deps.sh
bash scripts/build-core.sh
source scripts/dev-env.sh
java -Dfile.encoding=UTF-8 -cp "$COMPILER_CP" antlr.CompileCli \
  --input examples/06-if.txt --out-dir out-demo
```

診断結果は `out-demo/result.json` に保存されます。終了コードは成功時が `0`、ソースコードの誤りが `2`、システムやバックエンドの障害が `3`、引数の誤りが `64` です。

## HTTP API

サービスの起動後、次のコマンドでソースコードを送信できます。

```bash
curl -sS http://127.0.0.1:8000/api/v1/compilations \
  -H 'Content-Type: application/json' \
  -d '{"source":"int main(){ return 2+8; }"}'
```

HTTP 200 でもコンパイルに失敗する場合があります。`success`、`phase`、`diagnostics` を確認してください。既定のターゲットは `riscv64` です。32 ビット向けには `options.target` に `riscv32` を指定します。

## ライセンス

本プロジェクト独自のコードには [MIT ライセンス](../LICENSE) が適用されます。サードパーティ製のコンポーネントには、それぞれのライセンスが適用されます。

[API 仕様（中国語）](API.md) · [開発環境とテスト（中国語）](../README.md#本地开发) · [問題を報告する](https://github.com/xxuxx-git/compiler-web/issues)
