package com.yc.nadalsdkdemo.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;


import com.yc.nadalsdk.log.LogUtils;

import java.io.File;

public class GetBitmapFromFile {
	public static Bitmap getBitmapFromFile(File dst, int width, int height, Context mContext) {
		LogUtils.i("FragmentMine","dst--="+dst+",exists="+dst.exists());
		if (null != dst && dst.exists()) {
			BitmapFactory.Options opts = null;
			if (width > 0 && height > 0) {
				opts = new BitmapFactory.Options(); // 设置inJustDecodeBounds为true后，decodeFile并不分配空间，此时计算原始图片的长度和宽度
				opts.inJustDecodeBounds = true;
				BitmapFactory.decodeFile(dst.getPath(), opts);
				// 计算图片缩放比例
				final int minSideLength = Math.min(width, height);
				opts.inSampleSize = computeSampleSize(opts, minSideLength,
						width * height); // 这里一定要将其设置回false，因为之前我们将其设置成了true
				opts.inJustDecodeBounds = false;
				opts.inInputShareable = true;
				opts.inPurgeable = true;
			}
			try {
				Bitmap bitmap=BitmapFactory.decodeFile(dst.getPath(), opts);
				LogUtils.i("FragmentMine","return-1="+bitmap);
//				if (bitmap==null){
//					Uri uri = Uri.fromFile(dst);
//					bitmap = MediaStore.Images.Media.getBitmap(mContext.getContentResolver(), uri);
//					LogUtils.i("FragmentMine","return-2="+bitmap);
//				}
//                if (bitmap == null) {
//                    //decodeFile()无法获取bitmap时(错误: SkAndroidCodec::NewFromStream returned null), 尝试这种方式获取bitmap
//                    byte[] bytes = FileUtil.readFileContents(dst.getPath());
//                    if (bytes != null) {
//                        bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
//                    }
//                    LogUtils.i("FragmentMine","return-3="+bitmap);
//                }
				return bitmap;
			} catch (OutOfMemoryError e) {
				LogUtils.i("FragmentMine","OutOfMemoryError--e="+e);
				e.printStackTrace();
			}/* catch (FileNotFoundException e) {
				LogUtils.i("FragmentMine","FileNotFoundException--e="+e);
				e.printStackTrace();
			} catch (IOException e) {
				LogUtils.i("FragmentMine","IOException--e="+e);
				e.printStackTrace();
			}*/
		}
		return null;
	}

	public static int computeSampleSize(BitmapFactory.Options options,
			int minSideLength, int maxNumOfPixels) {
		int initialSize = computeInitialSampleSize(options, minSideLength,
				maxNumOfPixels);

		int roundedSize;
		if (initialSize <= 8) {
			roundedSize = 1;
			while (roundedSize < initialSize) {
				roundedSize <<= 1;
			}
		} else {
			roundedSize = (initialSize + 7) / 8 * 8;
		}

		return roundedSize;
	}

	private static int computeInitialSampleSize(BitmapFactory.Options options,
			int minSideLength, int maxNumOfPixels) {
		double w = options.outWidth;
		double h = options.outHeight;

		int lowerBound;
		if (maxNumOfPixels == -1) {
			lowerBound = 1;
		} else {
			lowerBound = (int) Math.ceil(Math.sqrt(w * h / maxNumOfPixels));
		}
		int upperBound;
		if (minSideLength == -1) {
			upperBound = 128;
		} else {
			upperBound = (int) Math.min(Math.floor(w / minSideLength), Math.floor(h / minSideLength));
		}
		if (upperBound < lowerBound) {
			// return the larger one when there is no overlapping zone.
			return lowerBound;
		}

		if ((maxNumOfPixels == -1) && (minSideLength == -1)) {
			return 1;
		} else if (minSideLength == -1) {
			return lowerBound;
		} else {
			return upperBound;
		}
	}
}
