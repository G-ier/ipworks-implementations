## ipworks-demo

Simple Java examples using IPWorks components. The project includes small, focused tasks that demonstrate TCP streaming, SFTP file transfer, ZIP utilities, and REST calls.

### Requirements
- Java (JDK) installed
- Maven
- IPWorks JARs in `lib/` (already referenced by `pom.xml`)

### Build
```bash
mvn -q package
```

This produces `target/ipworks-demo-1.1-SNAPSHOT.jar`.

## Situations
4 main scenarios will be looked at and implemented. These all come from a business context.

### Situation 1: TCP streaming sender/receiver
Implements a tiny TCP receiver (`TransferServer`) and a sender (`TransferClient`) using IPWorks `TCPServer` and `TCPClient`. The server binds to a port and streams incoming bytes to a file or stdout. The client reads from a file or stdin and forwards bytes to the server.

Notes:

You dont need to rebuild networking from scratch or wrestle with Indy again. The clean, reliable path is:
Use IPWorks TCP: a tiny server program listens on your static IP/port; your sender connects and forwards each “line” (bytes).
Frame the data (newline or length-prefix) so the receiver can reassemble cleanly.
Secure it with TLS if data is sensitive.
You can do this in Delphi (IPWokrs for Delphi) or in Java 21 / C# .NET 8—same architecture, same components.
Thats it, one TCP listener, one TCP sender. Now i will achieve this in Java so first of all i need to install the respective IPWorks dependencies (.jar files). After this step, i need to check out the specific documentation for implementing these 2 core concepts using Java. Docs say: TCPServer and TCPClient are the maoni classes to be used. Each of them have specifics like connectTo being used for connections and setDefaultSingleLineMode for enabling single line transportation. In addition to that I checked the right way to make the server listen to events and the most usual method is the one i also thought of initially, which is adding listenerEvents. The docs contain events and the DefaultTCPServerEventListener has 3 methods which should be overwritten in order to complete a simple data transfer: connectionRequest, dataIn, error. On the initial try, an eeror about sendBytes came up which was self-explanatory. I simply added IPWorksException handling which fixed the compilation error. During the implementation some small errors occurred which i fixed quickly. The overall testing setup was very simple: compile the code, start the server, start the client, use shasum to check the checksum for the file to send and the received file. 

### Situation 2: 
Implement a ZIP extractor and retrieve a singular item from the extracted files in one pass.

Notes:

You dont need to extract everything to a temp folder and clean up afterward; with IPWorks Zip the efficient path is to scan() the archive, locate the entry by basename, override its DecompressedName to point to your desired output path, and call extract() (or hook BeginFile and Skip others if you prefer extractAll()), which works the same in Java 21, or C# .NET 8; in my Java test I first installed the .jar dependency, read the docs on Zip, Files, DecompressedName, and events, then implemented a loop over zip.getFiles() to match the filename and reset its target path before extraction, and after fixing a small mix-up between CompressedName and DecompressedName and wrapping with IPWorksZipException handling, I compiled, ran against a ZIP with nested folders, and confirmed with shasum -a 256 that only the requested file was extracted directly into the output directory without the original folder structure.

### Situation 3: 
Configure a SFTP file transfer protocol to not use Host Key verification. 

Notes:

In production you should not disable the host key verification because that check is what prevents man-in-the-middle attacks, but during trial testing you can; with IPWorks SFTP the property to look at is setAcceptAnyServerHostKey(true), which tells the client to automatically trust the servers key and bypass manual verification, and in Java you simply configure your SFTP object with that before calling connect(), while in .NET its the same property name, so the full flow is: create the SFTP instance, set credentials, call setAcceptAnyServerHostKey(true), and then connect() to the host; in my test run I initially reproduced the error (“Servers host key has been rejected by user”), then toggled that property on, recompiled, and confirmed the transfer succeeded without prompts, though I also noted in my notes that the correct long-term approach is to capture the hosts fingerprint (via the SSHHostKey event) and store/compare it, which I verified by printing the event output during my run, so the quick fix for the trial is one boolean flag, and the secure fix for production is persisting and checking the fingerprint.

### Situation 4: 
Basic REST API iteraction.

Notes:

With IPWorks this turned out to be a clean solution: after a quick Google search and a look through the documentation to confirm which modules were best suited, I settled on the HTTP component for fetching and the Json parser for processing; I used Http.get() to call https://dummyjson.com/products, fed the payload into Json.setInput(), set the XPath to /products, and iterated with parser.getCount() to pull each title; coming from five years of REST API work this felt very natural, the component model mapped cleanly to what I already knew, and once the right modules were identified the implementation was minimal and worked exactly as expected.



Run examples (macOS/Linux):
```bash
# Terminal 1: start the server on port 5000, write to out.bin
java -cp target/ipworks-demo-1.0-SNAPSHOT.jar:lib/ipworks.jar com.example.ipworksdemo.TransferServer 5000 out.bin

# Terminal 2: send a file to the server
java -cp target/ipworks-demo-1.0-SNAPSHOT.jar:lib/ipworks.jar com.example.ipworksdemo.TransferClient 127.0.0.1 5000 ./input.bin

# Or stream from stdin
cat input.bin | java -cp target/ipworks-demo-1.0-SNAPSHOT.jar:lib/ipworks.jar com.example.ipworksdemo.TransferClient 127.0.0.1 5000
```

### Project layout
- `src/main/java/com/example/ipworksdemo/TransferServer.java`: TCP receiver using IPWorks `TCPServer`.
- `src/main/java/com/example/ipworksdemo/TransferClient.java`: TCP sender using IPWorks `TCPClient`.
- `src/main/java/com/example/ipworksdemo/SFTPTransfer.java`: SFTP example (stub).
- `src/main/java/com/example/ipworksdemo/Zip.java`: ZIP example (stub).
- `src/main/Rest.java`: REST example (stub).

### License
For demo use. Check your IPWorks license terms for redistribution.

#### Runtime licenses via environment/.env
You can provide runtime licenses without code changes using environment variables or a `.env` file in the project root (or working directory). Supported keys:

- IPWorks components (HTTP, TCP, SSH, etc.): `LICENSE` (preferred), `IPWORKS_LICENSE`, or `IPWORKS_RUNTIME_LICENSE`
- IPWorks Zip components: `LICENSE_ZIP` (preferred) or `IPWORKS_ZIP_LICENSE`

Order of precedence per key family:
1. Java system property (e.g. `-Dipworks.license=...` or `-Dipworkszip.license=...`)
2. Environment variable (e.g. `LICENSE`, `LICENSE_ZIP`)
3. `.env` / `.env.local` files
4. Classpath properties (`ipworks.properties` with key `ipworks.license`; `ipworkszip.properties` with key `ipworkszip.license`)

Example `.env` file:
```
# Generic license for IPWorks components
LICENSE="<paste IPWorks runtime license>"

# License for IPWorks ZIP
LICENSE_ZIP="<paste IPWorks ZIP runtime license>"
```


