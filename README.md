[![Release](https://jitpack.io/v/umjammer/vavi-nio-file-http.svg)](https://jitpack.io/#umjammer/vavi-nio-file-http)
[![Java CI](https://github.com/umjammer/vavi-nio-file-http/actions/workflows/maven.yml/badge.svg)](https://github.com/umjammer/vavi-nio-file-http/actions/workflows/maven.yml)
[![CodeQL](https://github.com/umjammer/vavi-nio-file-http/actions/workflows/codeql-analysis.yml/badge.svg)](https://github.com/umjammer/vavi-nio-file-http/actions/workflows/codeql-analysis.yml)
![Java](https://img.shields.io/badge/Java-17-b07219)

# vavi-nio-file-http

A Java NIO FileSystem implementation for http related.

### Status

| fs          | list | upload | download | copy | move | rm | mkdir | cache | watch | library                                          |
|-------------|:----:|:------:|:--------:|:----:|:----:|:--:|:-----:|:-----:|:-----:|--------------------------------------------------|
| ftpoverhttp |  ✅️  |        |    ?     |      |      |    |       |       |       | this                                             |
| https       |  ✅️  |   -    |    ?     |  -   |  -   | -  |   -   |   -   |   -   | [http-nio](https://github.com/umjammer/http-nio) |

## Install

 * [maven](https://jitpack.io/#umjammer/vavi-nio-file-http)

## Usage

### JSR-203 & fuse

```java
    URI uri = URI.create("ftpoverhttp://foo:bar@127.0.0.1:8090/?proxyHost=127.0.0.1&proxyPort=8080");
    fs = FileSystems.newFileSystem(uri, Collections.emptyList());
    Fuse fuse = Fuse.getFuse().mount(fs, MOUNT_POINT, Collections.emptyList());
```

## References

 * https://github.com/christian-schlichtherle/truevfs (cannot recognize as folder?)
 * https://github.com/broadinstitute/http-nio 🎯
 * https://github.com/broadinstitute/alfre (cannot maven)
 * https://github.com/Isona/dirble

## TODO

 * ~~how about wget https://github.com/winneryong/wget~~
