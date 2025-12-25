package utils;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.example.wheredidiputit.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PhotoPicker {

    public interface OnPhotoPickedListener {
        void onPhotoPicked(String photoPath);
        void onError(Exception e);
    }

    private final Fragment fragment;
    private final String filePrefix;
    private ActivityResultLauncher<Intent> pickImageLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<String[]> permissionLauncher;
    private Uri tempCameraUri;
    private OnPhotoPickedListener listener;

    private static final String[] CAMERA_PERMISSIONS = {
            Manifest.permission.CAMERA
    };

    private static final String[] GALLERY_PERMISSIONS = {
            Manifest.permission.READ_EXTERNAL_STORAGE
    };

    private static final String[] READ_MEDIA_PERMISSIONS = {
            Manifest.permission.READ_MEDIA_IMAGES
    };

    public PhotoPicker(Fragment fragment, String filePrefix) {
        this.fragment = fragment;
        this.filePrefix = filePrefix;
        setupImagePickers();
        setupPermissionLauncher();
    }

    public void setOnPhotoPickedListener(OnPhotoPickedListener listener) {
        this.listener = listener;
    }

    private void setupPermissionLauncher() {
        permissionLauncher = fragment.registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                permissions -> {
                    Boolean allGranted = true;
                    for (Boolean granted : permissions.values()) {
                        if (!granted) {
                            allGranted = false;
                            break;
                        }
                    }

                    if (allGranted) {
                        launchCameraInternal();
                    } else {
                        if (listener != null) {
                            listener.onError(new Exception("Необходимы разрешения для использования камеры"));
                        }
                    }
                }
        );
    }

    private void setupImagePickers() {
        pickImageLauncher = fragment.registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            String path = copyImageToInternalStorage(fragment.requireContext(), uri);
                            if (path != null && listener != null) {
                                listener.onPhotoPicked(path);
                            } else if (listener != null) {
                                listener.onError(new Exception("Не удалось сохранить фото из галереи"));
                            }
                        }
                    }
                }
        );

        cameraLauncher = fragment.registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && tempCameraUri != null) {
                        try {
                            String photoPath = getRealPathFromURI(fragment.requireContext(), tempCameraUri);
                            if (photoPath != null && new File(photoPath).exists()) {
                                if (listener != null) {
                                    listener.onPhotoPicked(photoPath);
                                }
                            } else {
                                photoPath = copyCameraImageToInternalStorage(fragment.requireContext(), tempCameraUri);
                                if (photoPath != null && listener != null) {
                                    listener.onPhotoPicked(photoPath);
                                } else if (listener != null) {
                                    listener.onError(new Exception("Не удалось получить фото с камеры"));
                                }
                            }
                        } catch (Exception e) {
                            if (listener != null) {
                                listener.onError(new Exception("Ошибка обработки фото: " + e.getMessage()));
                            }
                        }
                    } else if (result.getResultCode() == Activity.RESULT_CANCELED) {
                        if (listener != null) {
                            listener.onError(new Exception("Съемка отменена"));
                        }
                    }
                }
        );
    }

    public void showImagePickerDialog() {
        String[] options = {"Сделать фото", "Выбрать из галереи", "Отмена"};

        new AlertDialog.Builder(fragment.requireContext(), R.style.RoundedDialog)
                .setTitle("Выберите источник фото")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            launchCamera();
                            break;
                        case 1:
                            pickFromGallery();
                            break;
                    }
                })
                .show();
    }

    private void pickFromGallery() {
        if (hasGalleryPermissions()) {
            launchGallery();
        } else {
            requestGalleryPermissions();
        }
    }

    private void launchGallery() {
        try {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            intent.setType("image/*");
            pickImageLauncher.launch(intent);
        } catch (Exception e) {
            if (listener != null) {
                listener.onError(new Exception("Не удалось открыть галерею: " + e.getMessage()));
            }
        }
    }

    private void launchCamera() {
        if (hasCameraPermissions()) {
            launchCameraInternal();
        } else {
            requestCameraPermissions();
        }
    }

    private void launchCameraInternal() {
        try {
            File imagesDir = new File(fragment.requireContext().getFilesDir(), "images");
            if (!imagesDir.exists()) {
                boolean created = imagesDir.mkdirs();
                if (!created) {
                    throw new Exception("Не удалось создать директорию для фото");
                }
            }

            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String imageFileName = filePrefix + timeStamp + ".jpg";
            File imageFile = new File(imagesDir, imageFileName);

            tempCameraUri = FileProvider.getUriForFile(
                    fragment.requireContext(),
                    fragment.requireContext().getPackageName() + ".fileprovider",
                    imageFile
            );

            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, tempCameraUri);
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);

            cameraLauncher.launch(intent);

        } catch (Exception e) {
            if (listener != null) {
                listener.onError(new Exception("Не удалось запустить камеру: " + e.getMessage()));
            }
        }
    }

    private boolean hasCameraPermissions() {
        return ContextCompat.checkSelfPermission(fragment.requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private boolean hasGalleryPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(fragment.requireContext(), Manifest.permission.READ_MEDIA_IMAGES)
                    == PackageManager.PERMISSION_GRANTED;
        } else {
            return ContextCompat.checkSelfPermission(fragment.requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED;
        }
    }

    private void requestCameraPermissions() {
        permissionLauncher.launch(CAMERA_PERMISSIONS);
    }

    private void requestGalleryPermissions() {
        String[] permissions;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions = READ_MEDIA_PERMISSIONS;
        } else {
            permissions = GALLERY_PERMISSIONS;
        }
        permissionLauncher.launch(permissions);
    }

    private String copyImageToInternalStorage(Context context, Uri uri) {
        try {
            ContentResolver resolver = context.getContentResolver();
            InputStream in = resolver.openInputStream(uri);
            if (in == null) {
                return null;
            }

            File imagesDir = new File(context.getFilesDir(), "images");
            if (!imagesDir.exists()) {
                imagesDir.mkdirs();
            }

            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String imageFileName = filePrefix + timeStamp + ".jpg";
            File outFile = new File(imagesDir, imageFileName);

            FileOutputStream out = new FileOutputStream(outFile);

            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) > 0) {
                out.write(buffer, 0, len);
            }

            in.close();
            out.flush();
            out.close();

            return outFile.getAbsolutePath();

        } catch (Exception e) {
            return null;
        }
    }

    private String copyCameraImageToInternalStorage(Context context, Uri cameraUri) {
        try {
            InputStream in = context.getContentResolver().openInputStream(cameraUri);
            if (in == null) {
                return null;
            }

            File imagesDir = new File(context.getFilesDir(), "images");
            if (!imagesDir.exists()) {
                imagesDir.mkdirs();
            }

            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String imageFileName = filePrefix + timeStamp + "_camera.jpg";
            File outFile = new File(imagesDir, imageFileName);

            FileOutputStream out = new FileOutputStream(outFile);

            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) > 0) {
                out.write(buffer, 0, len);
            }

            in.close();
            out.flush();
            out.close();

            return outFile.getAbsolutePath();

        } catch (Exception e) {
            return null;
        }
    }

    private String getRealPathFromURI(Context context, Uri contentUri) {
        try {
            if (contentUri.getScheme().equals("content")) {
                File file = new File(contentUri.getPath());
                String path = file.getAbsolutePath();
                if (new File(path).exists()) {
                    return path;
                }
                String[] proj = { MediaStore.Images.Media.DATA };
                try (Cursor cursor = context.getContentResolver().query(contentUri, proj, null, null, null)) {
                    if (cursor != null && cursor.moveToFirst()) {
                        int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                        String filePath = cursor.getString(column_index);
                        if (filePath != null && new File(filePath).exists()) {
                            return filePath;
                        }
                    }
                }
            }
            return contentUri.getPath();

        } catch (Exception e) {
            return null;
        }
    }

    public void cleanup() {
        if (tempCameraUri != null) {
            fragment.requireContext().revokeUriPermission(tempCameraUri,
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        }
    }
}
