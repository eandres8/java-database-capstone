# Deploy

## docker image build

### Create image

```bash
docker build -t smart-clinic-backend .
```

### Run docker image

* `-d` runs the container in detached mode
* `-p 8080:8080` maps container port 8080 to the host
* `--name smart-clinic` gives your container a name

```bash
docker run -d -p 8080:8080 --name smart-clinic smart-clinic-backend
```

### Tag Image

```bash
docker tag smart-clinic-backend your-docker-username/smart-clinic-backend:latest
```

### 
Docker Best Practices

Here are some best practices to follow when building Docker images and running containers:

* Image optimization
  - Use multi-stage builds to separate build and runtime dependencies
  - Start with minimal base images like Alpine or slim variants where possible
  - Avoid installing unnecessary tools or dependencies in the final image
  - Clean up intermediate files (e.g., Maven cache) if not using multi-stage

* Security
  - Don't run containers as root unless necessary
  - Use `.dockerignore` to avoid copying unnecessary files into the image
  - Scan your images regularly for known vulnerabilities using tools like `docker scan

* Container management
  - Use explicit versions for base images to avoid unexpected changes
  - Use health checks in production to detect container failures
  - Use environment variables to configure containers at runtime

Following these practices ensures your Dockerized apps are lean, secure, and maintainable.