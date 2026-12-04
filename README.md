# ImageLab Android — Digital Image Processing Studio

**ImageLab Android** is a native Android application that brings essential Digital Image Processing (DIP) operations to mobile devices. It provides an interactive workspace where users can import images, apply different image-processing techniques, analyze image properties, visualize intensity histograms, and save processed results directly to their devices.

Developed using **Java and the Android SDK**, the application performs image processing locally on the device without requiring a database, backend server, or internet connection.

## Features

### 1. Image Import
- Import JPG, JPEG, and PNG images using the Android document picker.
- Preview the original image.
- Automatically decode large images at a reduced resolution to manage memory usage.

### 2. Color and Intensity Processing
- Grayscale conversion.
- RGB channel extraction (Red, Green, and Blue).
- Brightness and contrast adjustment.
- Gamma correction.
- Image negative.
- Binary thresholding.
- Histogram equalization.

### 3. Image Filtering and Smoothing
- Average filtering.
- Gaussian filtering.
- Median filtering.

### 4. Edge Detection
- Sobel operator.
- Prewitt operator.
- Laplacian operator.
- Canny-style edge detection using gradient magnitude thresholds.

### 5. Image Transformation
- Image resizing.
- Image rotation.

### 6. Image Analysis and Visualization
- Original and processed image previews.
- Image dimensions and pixel count.
- Mean intensity and intensity range.
- Intensity histogram visualization.
- Pixel value inspection using X and Y coordinates.
- Before-and-after image comparison.

### 7. Save Processed Images
- Save processed images directly to the device.
- Export results to the `Pictures/ImageLab` directory using Android MediaStore.

## Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java |
| Platform | Native Android |
| Development Environment | Android Studio |
| Build System | Gradle |
| Android SDK | API 35 |
| Minimum Android Version | Android 6.0 (API 23) |
| Java Version | Java 17 |
| Android Library | AndroidX Annotation |

## Project Configuration

| Configuration | Value |
|---|---|
| Application Name | ImageLab |
| Application ID | `com.imagelab` |
| Namespace | `com.imagelab` |
| Version Code | 2 |
| Version Name | 2.0 |
| Minimum SDK | 23 |
| Compile SDK | 35 |
| Target SDK | 35 |

## Getting Started

### Requirements

Before running the application, make sure you have:

- Android Studio.
- JDK 17 (Android Studio's embedded JDK is recommended).
- Android SDK Platform 35.
- An Android device or emulator.
- Internet connection for the initial Gradle dependency and plugin downloads.

### Installation and Setup

#### 1. Clone the Repository

Open a terminal and run:

```bash
git clone https://github.com/YOUR-USERNAME/ImageLab-Android.git
```

Replace `YOUR-USERNAME` with your GitHub username.

Alternatively, download the repository as a ZIP file and extract it.

#### 2. Open the Project in Android Studio

1. Launch Android Studio.
2. Select **Open**.
3. Navigate to the extracted `ImageLab-Android` project folder.
4. Select the project and open it.
5. Allow Gradle to synchronize the project.

#### 3. Configure the JDK

Make sure Android Studio is using JDK 17.

You can check this under:

**File → Settings → Build, Execution, Deployment → Build Tools → Gradle**

Select the embedded JDK or another JDK 17 installation.

#### 4. Connect an Android Device or Start an Emulator

You can run ImageLab using either:

- A physical Android phone with USB debugging enabled.
- An Android Virtual Device (AVD) configured through Android Studio Device Manager.

#### 5. Build and Run the Application

Click the **Run (▶)** button in Android Studio and select your connected device or emulator.

Alternatively, generate an APK using:

**Build → Build Bundle(s) / APK(s) → Build APK(s)**

After a successful build, Android Studio will provide access to the generated APK file.

## How to Use ImageLab

1. Launch the ImageLab application.
2. Tap **Choose Image from Gallery** to import an image.
3. Select an image-processing operation from the Processing Controls section.
4. Adjust the available parameters using the sliders.
5. Tap **Apply Processing** to process the image.
6. Compare the original and processed images.
7. Explore the image statistics and intensity histogram.
8. Use the Pixel Inspector to examine pixel values at specific coordinates.
9. Save the processed image to your device.

## Application Design

The application follows a structured workspace with the following sections:

- **01 — Upload Image:** Import an image from the device.
- **02 — Processing Controls:** Select operations and adjust parameters.
- **03 — Before & After:** Compare original and processed images.
- **04 — Image Analysis:** Explore image statistics and pixel values.
- **05 — Intensity Histogram:** Visualize the distribution of pixel intensities.

## Performance and Technical Notes

- **On-Device Processing:** All image-processing operations are performed locally on the Android device.
- **No Backend Required:** The application does not require a Flask server, database, or external processing service.
- **Image Decoding:** Imported images are decoded to a maximum of approximately 12 megapixels to reduce memory consumption.
- **Processing Performance:** Large filters and image operations can be CPU-intensive, and performance depends on the device hardware.
- **Canny Implementation:** The Canny option uses a lightweight gradient-magnitude threshold implementation. It is not a byte-for-byte replacement for OpenCV's Canny implementation.
- **Image Storage:** Images remain on the device. Imported images are not uploaded to an external server.
- **Saving Results:** Processed images are saved through Android MediaStore to `Pictures/ImageLab`.

## Project Purpose

ImageLab Android was developed as a Digital Image Processing project to explore and implement fundamental image-processing techniques in a native mobile environment.

The application combines different DIP algorithms with image analysis and visualization tools, allowing users to experiment with image transformations and observe their effects directly on an Android device.

## License

This project is licensed under Apache License 2.0. See the LICENSE file for details.
